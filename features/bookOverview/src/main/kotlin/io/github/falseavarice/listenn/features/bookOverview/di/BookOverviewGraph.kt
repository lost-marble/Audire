package io.github.falseavarice.listenn.features.bookOverview.di

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.GraphExtension
import io.github.falseavarice.listenn.features.bookOverview.bottomSheet.BottomSheetViewModel
import io.github.falseavarice.listenn.features.bookOverview.deleteBook.DeleteBookViewModel
import io.github.falseavarice.listenn.features.bookOverview.editTitle.EditBookTitleViewModel
import io.github.falseavarice.listenn.features.bookOverview.fileCover.FileCoverViewModel
import io.github.falseavarice.listenn.features.bookOverview.overview.BookOverviewViewModel

abstract class BookOverviewScope private constructor()

@GraphExtension(scope = BookOverviewScope::class)
interface BookOverviewGraph {
  val bookOverviewViewModel: BookOverviewViewModel
  val editBookTitleViewModel: EditBookTitleViewModel
  val bottomSheetViewModel: BottomSheetViewModel
  val deleteBookViewModel: DeleteBookViewModel
  val fileCoverViewModel: FileCoverViewModel

  @GraphExtension.Factory
  @ContributesTo(AppScope::class)
  interface Factory {
    fun create(): BookOverviewGraph

    @ContributesTo(AppScope::class)
    interface Provider {
      val bookOverviewGraphProviderFactory: Factory
    }
  }
}
