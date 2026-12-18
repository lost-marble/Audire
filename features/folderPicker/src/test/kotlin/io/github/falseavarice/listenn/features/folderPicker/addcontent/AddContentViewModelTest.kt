package io.github.falseavarice.listenn.features.folderPicker.addcontent

import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.falseavarice.listenn.core.data.folders.FolderType
import io.github.falseavarice.listenn.features.folderPicker.folderPicker.FileTypeSelection
import io.github.falseavarice.listenn.navigation.Destination
import io.github.falseavarice.listenn.navigation.Navigator
import io.github.falseavarice.listenn.navigation.Origin
import io.mockk.mockk
import io.mockk.verify
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AddContentViewModelTest {

  private val navigator = mockk<Navigator>(relaxed = true)

  @Test
  fun `add folder navigates to SelectFolderType on onboarding`() {
    val viewModel = AddContentViewModel(navigator, Origin.Onboarding)
    val uri = mockk<Uri>()
    viewModel.add(uri, FileTypeSelection.Folder)

    verify { navigator.goTo(Destination.SelectFolderType(uri, Origin.Onboarding)) }
  }

  @Test
  fun `add folder navigates to SelectFolderType on default origin`() {
    val viewModel = AddContentViewModel(navigator, Origin.Default)
    val uri = mockk<Uri>()
    viewModel.add(uri, FileTypeSelection.Folder)

    verify { navigator.goTo(Destination.SelectFolderType(uri, Origin.Default)) }
  }

  @Test
  fun `add file verifies the import before advancing onboarding`() {
    val viewModel = AddContentViewModel(navigator, Origin.Onboarding)
    val uri = mockk<Uri>()
    viewModel.add(uri, FileTypeSelection.File)

    verify { navigator.goTo(Destination.ImportAudiobooks(uri, FolderType.SingleFile, Origin.Onboarding)) }
    verify(exactly = 0) { navigator.goTo(Destination.OnboardingBatteryOptimization) }
  }
}
