package io.github.falseavarice.listenn.features.folderPicker.folderPicker

import android.net.Uri
import io.github.falseavarice.listenn.core.data.folders.FolderType

data class FolderPickerViewState(
  val items: List<Item>,
  val showActions: Boolean = true,
  val reconnecting: Boolean = false,
  val reconnectError: Int? = null,
) {

  data class Item(
    val name: String,
    val id: Uri,
    val folderType: FolderType,
    val available: Boolean = true,
  ) : Comparable<Item> {
    override fun compareTo(other: Item): Int {
      return compareValuesBy(this, other, { it.folderType }, { it.name })
    }
  }
}
