package io.github.falseavarice.listenn.core.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import java.io.File
import java.time.Instant

@Entity(tableName = "content2")
public data class BookContent(
  @PrimaryKey
  val id: BookId,
  val playbackSpeed: Float,
  val skipSilence: Boolean,
  val isActive: Boolean,
  val lastPlayedAt: Instant,
  val author: String?,
  val name: String,
  val addedAt: Instant,
  val chapters: List<ChapterId>,
  val currentChapter: ChapterId,
  val positionInChapter: Long,
  val cover: File?,
  @ColumnInfo(defaultValue = "0")
  val gain: Float,
  val genre: String?,
  val narrator: String?,
  val series: String?,
  val part: String?,
  @ColumnInfo(defaultValue = "")
  public val equalizer: String = "",
  val synopsis: String? = null,
  val nextSeriesTitle: String? = null,
  val openLibraryWorkKey: String? = null,
  val openLibrarySeriesKey: String? = null,
  val onlineDetailsFetchedAt: Long? = null,
  // Keep a resume point across partial listings until playback moves elsewhere.
  val missingChapter: ChapterId? = null,
  val missingPositionMs: Long? = null,
) {

  @Ignore
  public val currentChapterIndex: Int = chapters.indexOf(currentChapter)

  public val coverUrl: String? get() = cover?.toURI()?.toString()

  public val equalizerSetting: EqualizerSetting get() = EqualizerSetting.fromString(equalizer)

  init {
    require(currentChapter in chapters && positionInChapter >= 0) {
      "invalid data in $this"
    }
  }
}

public fun BookContent.clearCatalogDetails(): BookContent = copy(
  synopsis = null,
  nextSeriesTitle = null,
  openLibraryWorkKey = null,
  openLibrarySeriesKey = null,
  onlineDetailsFetchedAt = null,
)
