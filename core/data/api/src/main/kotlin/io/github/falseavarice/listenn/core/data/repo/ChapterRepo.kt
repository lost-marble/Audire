package io.github.falseavarice.listenn.core.data.repo

import io.github.falseavarice.listenn.core.data.Chapter
import io.github.falseavarice.listenn.core.data.ChapterId
import java.time.Instant

public interface ChapterRepo {
  public suspend fun get(id: ChapterId): Chapter?

  public suspend fun put(chapter: Chapter)
}

public suspend inline fun ChapterRepo.getOrPut(
  id: ChapterId,
  lastModified: Instant,
  fileSize: Long,
  defaultValue: () -> Chapter?,
): Chapter? {
  val chapter = get(id)
  if (chapter != null && chapter.fileLastModified == lastModified && chapter.fileSize == fileSize) {
    return chapter
  }
  return defaultValue()?.also { put(it) }
}
