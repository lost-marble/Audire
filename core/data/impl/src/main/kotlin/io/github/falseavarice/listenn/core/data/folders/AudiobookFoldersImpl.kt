package io.github.falseavarice.listenn.core.data.folders

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import androidx.datastore.core.DataStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import io.github.falseavarice.listenn.core.analytics.api.Analytics
import io.github.falseavarice.listenn.core.documentfile.CachedDocumentFile
import io.github.falseavarice.listenn.core.documentfile.CachedDocumentFileFactory
import io.github.falseavarice.listenn.core.logging.api.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
public class AudiobookFoldersImpl
internal constructor(
  @RootAudiobookFoldersStore
  private val rootAudioBookFoldersStore: DataStore<Set<@JvmSuppressWildcards Uri>>,
  @SingleFolderAudiobookFoldersStore
  private val singleFolderAudiobookFoldersStore: DataStore<Set<@JvmSuppressWildcards Uri>>,
  @SingleFileAudiobookFoldersStore
  private val singleFileAudiobookFoldersStore: DataStore<Set<@JvmSuppressWildcards Uri>>,
  @AuthorAudiobookFoldersStore
  private val authorAudiobookFoldersStore: DataStore<Set<@JvmSuppressWildcards Uri>>,
  private val context: Context,
  private val cachedDocumentFileFactory: CachedDocumentFileFactory,
  private val analytics: Analytics,
  private val persistedUriPermissions: PersistedUriPermissions,
) : AudiobookFolders {

  private val permissionChanges = MutableStateFlow(0L)

  public override fun all(): Flow<Map<FolderType, List<DocumentFileWithUri>>> {
    return sources().map { sources ->
      val byType = sources.groupBy { it.type }
      FolderType.entries.associateWith { type ->
        byType[type].orEmpty().mapNotNull { source ->
          source.documentFile?.let { DocumentFileWithUri(it, source.uri) }
        }
      }
    }
  }

  public override fun sources(): Flow<List<AudiobookSource>> {
    val folderTypes = FolderType.entries.map { type -> dataStore(type).data.map { type to it } }
    return combine(folderTypes) { it.toList() }
      .combine(permissionChanges) { sources, _ ->
        val readableUris = persistedUriPermissions.persistedUris()
        sources.flatMap { (type, uris) ->
          uris.map { uri ->
            val document = if (uri in readableUris) {
              uri.toDocumentFile(type).takeIf { if (type == FolderType.SingleFile) it.isFile else it.isDirectory }
            } else {
              null
            }
            AudiobookSource(uri, type, document)
          }
        }
      }
      .flowOn(Dispatchers.IO)
  }

  private fun Uri.toDocumentFile(folderType: FolderType): CachedDocumentFile {
    val uri = when (folderType) {
      FolderType.SingleFile -> this
      FolderType.SingleFolder,
      FolderType.Root,
      FolderType.Author,
      -> {
        DocumentsContract.buildDocumentUriUsingTree(
          this,
          DocumentsContract.getTreeDocumentId(this),
        )
      }
    }
    return cachedDocumentFileFactory.create(uri)
  }

  public override suspend fun add(
    uri: Uri,
    type: FolderType,
  ): Boolean {
    val resolver = context.contentResolver
    val readPermission = Intent.FLAG_GRANT_READ_URI_PERMISSION
    try {
      resolver.takePersistableUriPermission(uri, readPermission or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
    } catch (_: SecurityException) {
      resolver.takePersistableUriPermission(uri, readPermission)
    }
    analytics.event("add_folder", mapOf("type" to type.name))
    var added = false
    dataStore(type).updateData { folders ->
      added = uri !in folders
      folders + uri
    }
    permissionChanges.update { it + 1 }
    return added
  }

  public override suspend fun remove(
    uri: Uri,
    folderType: FolderType,
  ) {
    analytics.event("remove_folder", mapOf("type" to folderType.name))
    dataStore(folderType).updateData { it - uri }
    if (FolderType.entries.any { uri in dataStore(it).data.first() }) return
    val resolver = context.contentResolver
    val permissions = resolver.persistedUriPermissions.firstOrNull { it.uri == uri } ?: return
    val read = if (permissions.isReadPermission) Intent.FLAG_GRANT_READ_URI_PERMISSION else 0
    val write = if (permissions.isWritePermission) Intent.FLAG_GRANT_WRITE_URI_PERMISSION else 0
    try {
      resolver.releasePersistableUriPermission(uri, read or write)
    } catch (_: SecurityException) {
      Logger.w("Could not release uri permission for $uri")
    }
  }

  private fun dataStore(type: FolderType): DataStore<Set<Uri>> {
    return when (type) {
      FolderType.SingleFile -> singleFileAudiobookFoldersStore
      FolderType.SingleFolder -> singleFolderAudiobookFoldersStore
      FolderType.Root -> rootAudioBookFoldersStore
      FolderType.Author -> authorAudiobookFoldersStore
    }
  }

  public override suspend fun hasAnyFolders(): Boolean {
    return FolderType.entries.any {
      dataStore(it).data.first().isNotEmpty()
    }
  }
}
