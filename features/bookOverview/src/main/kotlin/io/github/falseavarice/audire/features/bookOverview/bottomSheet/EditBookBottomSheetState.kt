package io.github.falseavarice.audire.features.bookOverview.bottomSheet

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import io.github.falseavarice.audire.core.ui.icons.AudireIcons
import io.github.falseavarice.audire.core.strings.R as StringsR

internal data class EditBookBottomSheetState(val items: List<BottomSheetItem>)

enum class BottomSheetItem(
  @StringRes val titleRes: Int,
  val icon: ImageVector,
) {
  Title(StringsR.string.book_edit_name_label, AudireIcons.Title),
  InternetCover(StringsR.string.book_edit_cover_internet, AudireIcons.Download),
  FileCover(StringsR.string.book_edit_cover_file, AudireIcons.Image),
  DeleteBook(StringsR.string.book_delete_bottom_sheet_title, AudireIcons.Delete),
  BookCategoryMarkAsNotStarted(StringsR.string.book_category_action_mark_not_started, AudireIcons.HourglassEmpty),
  BookCategoryMarkAsCurrent(StringsR.string.book_category_action_mark_current, AudireIcons.NotStarted),
  BookCategoryMarkAsCompleted(StringsR.string.book_category_action_mark_completed, AudireIcons.Done),
}
