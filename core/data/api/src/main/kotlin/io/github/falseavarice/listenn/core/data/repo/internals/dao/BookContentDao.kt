package io.github.falseavarice.listenn.core.data.repo.internals.dao

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.FtsOptions.TOKENIZER_UNICODE61
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import io.github.falseavarice.listenn.core.data.BookContent
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.ChapterId
import java.time.Instant

public data class BookProgress(
  val id: BookId,
  val currentChapter: ChapterId,
  val positionInChapter: Long,
  val lastPlayedAt: Instant,
  val missingChapter: ChapterId?,
  val missingPositionMs: Long?,
)

public data class BookActivity(
  val id: BookId,
  val isActive: Boolean,
)

@Dao
public interface BookContentDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  public suspend fun insert(content: BookContent)

  @Update(entity = BookContent::class)
  public suspend fun updateActivity(changes: List<BookActivity>)

  @Update(entity = BookContent::class)
  public suspend fun updateProgress(progress: BookProgress)

  @Update
  public suspend fun update(content: BookContent)

  @Query("SELECT * FROM content2")
  public suspend fun all(): List<BookContent>

  @Query(
    """
  SELECT id
  FROM bookSearchFts
  WHERE bookSearchFts MATCH :query
  AND isActive = 1
    """,
  )
  public suspend fun search(query: String): List<BookId>
}

@Entity(tableName = "bookSearchFts")
@Fts4(
  contentEntity = BookContent::class,
  tokenizer = TOKENIZER_UNICODE61,
  notIndexed = ["id", "isActive"],
)
public data class BookSearchFts(
  val name: String,
  val author: String?,
  val genre: String?,
  val narrator: String?,
  val series: String?,
  val part: String?,
  val id: BookId,
  val isActive: Boolean,
)
