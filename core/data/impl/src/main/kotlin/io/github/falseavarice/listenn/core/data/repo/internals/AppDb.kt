package io.github.falseavarice.listenn.core.data.repo.internals

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import io.github.falseavarice.listenn.core.data.BookContent
import io.github.falseavarice.listenn.core.data.Bookmark
import io.github.falseavarice.listenn.core.data.Chapter
import io.github.falseavarice.listenn.core.data.ListeningStatistic
import io.github.falseavarice.listenn.core.data.RecentBookSearch
import io.github.falseavarice.listenn.core.data.repo.internals.dao.BookContentDao
import io.github.falseavarice.listenn.core.data.repo.internals.dao.BookSearchFts
import io.github.falseavarice.listenn.core.data.repo.internals.dao.BookmarkDao
import io.github.falseavarice.listenn.core.data.repo.internals.dao.ChapterDao
import io.github.falseavarice.listenn.core.data.repo.internals.dao.ListeningStatisticDao
import io.github.falseavarice.listenn.core.data.repo.internals.dao.RecentBookSearchDao
import io.github.falseavarice.listenn.core.data.repo.internals.migrations.Migration56

@Database(
  entities = [
    Chapter::class,
    BookContent::class,
    Bookmark::class,
    BookSearchFts::class,
    RecentBookSearch::class,
    ListeningStatistic::class,
  ],
  version = AppDb.VERSION,
  autoMigrations = [
    AutoMigration(from = 51, to = 52),
    AutoMigration(from = 52, to = 53),
    AutoMigration(from = 54, to = 55),
    AutoMigration(from = 55, to = 56),
    AutoMigration(from = 56, to = 57, spec = Migration56::class),
    AutoMigration(from = 57, to = 58),
    AutoMigration(from = 58, to = 59),
    AutoMigration(from = 59, to = 60),
    AutoMigration(from = 60, to = 61),
    AutoMigration(from = 61, to = 62),
    AutoMigration(from = 62, to = 63),
    AutoMigration(from = 63, to = 64),
  ],
)
@TypeConverters(Converters::class)
public abstract class AppDb : RoomDatabase() {

  public abstract fun chapterDao(): ChapterDao
  public abstract fun bookContentDao(): BookContentDao
  public abstract fun bookmarkDao(): BookmarkDao
  public abstract fun listeningStatisticDao(): ListeningStatisticDao
  public abstract fun recentBookSearchDao(): RecentBookSearchDao

  internal companion object {
    const val VERSION = 64
    const val DATABASE_NAME = "autoBookDB"
  }
}
