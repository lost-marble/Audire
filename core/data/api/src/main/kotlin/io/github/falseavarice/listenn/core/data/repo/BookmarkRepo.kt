package io.github.falseavarice.listenn.core.data.repo

import io.github.falseavarice.listenn.core.data.Book
import io.github.falseavarice.listenn.core.data.BookContent
import io.github.falseavarice.listenn.core.data.Bookmark

public interface BookmarkRepo {
  public suspend fun deleteBookmark(id: Bookmark.Id)

  public suspend fun addBookmark(bookmark: Bookmark)

  @IgnorableReturnValue
  public suspend fun addBookmarkAtBookPosition(
    book: Book,
    title: String?,
    setBySleepTimer: Boolean,
  ): Bookmark

  public suspend fun bookmarks(book: BookContent): List<Bookmark>
}
