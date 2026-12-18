package io.github.falseavarice.audire.core.data.folders

import android.net.Uri

public interface PersistedUriPermissions {
  public fun persistedUris(): Set<Uri>
}
