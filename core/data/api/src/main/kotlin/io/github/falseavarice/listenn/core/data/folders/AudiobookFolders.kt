package io.github.falseavarice.listenn.core.data.folders

import android.net.Uri
import io.github.falseavarice.listenn.core.documentfile.CachedDocumentFile
import kotlinx.coroutines.flow.Flow

public interface AudiobookFolders {
  public fun all(): Flow<Map<FolderType, List<DocumentFileWithUri>>>

  /** Includes sources waiting for permission or for storage to become available again. */
  public fun sources(): Flow<List<AudiobookSource>>

  /** Persists access to a source and returns whether it was newly registered. */
  public suspend fun add(
    uri: Uri,
    type: FolderType,
  ): Boolean

  public suspend fun remove(
    uri: Uri,
    folderType: FolderType,
  )

  public suspend fun hasAnyFolders(): Boolean
}

public data class AudiobookSource(
  val uri: Uri,
  val type: FolderType,
  val documentFile: CachedDocumentFile?,
)

public data class DocumentFileWithUri(
  val documentFile: CachedDocumentFile,
  val uri: Uri,
)
