# Audire

Audire is an independent, free and open-source audiobook player for Android. Play audiobooks stored on your device and pick up where you left off without an account.

## What you can do

- Add a single audio file, a folder containing one book, or a library folder with one subfolder per book.
- Browse and jump between chapters, save bookmarks, and resume from your last position.
- Adjust playback speed and equalizer settings, set separate rewind and fast-forward intervals, and use a sleep timer.
- Read a synopsis from embedded metadata or Open Library when available.
- Use Material You Dark by default or choose another theme in Preferences.

Audio playback and library management work offline. Online cover and book-detail lookups require an internet connection.

If Android loses access to an audiobook source, choose **Reconnect audiobook folders** in the library and select the original file or folder again. If the source is on removable storage, reconnect it first. If it was moved, return it to its original location to keep its listening progress and bookmarks.

If a chapter temporarily disappears during a scan, Audire remembers its resume point. When the chapter returns at the same location, Audire restores that position unless you have made progress elsewhere in the book. Empty books disappear from the library until audio is available again.

## Storage and upgrades

Audire uses the application ID `io.github.falseavarice.audire`. Android installs it separately from any app with a different ID, including the `.preview` build. Settings, bookmarks, and playback progress do not transfer automatically. Add your audiobook folders in Audire and check your library before removing any previous installation.

For writable audiobook folders, Audire syncs listening history and cover copies to `!Audire Audiobook Player Statistics` or `!Audire Preview Audiobook Player Statistics`. Previous shared exports are left untouched.

Audire groups listening time by book and calendar month. It exports changes when the app goes into the background or you remove it from recent apps. If audio continues in the background, Audire also exports the remaining time when playback stops. Playback positions are saved separately so resuming a book does not depend on the export.

After upgrading, you may need to add your home screen widget again. For Tasker integrations, use the broadcast action `io.github.falseavarice.audire.WidgetAction`.

## Download

Audire requires Android 9 or later. Download the APK from [GitHub Releases](https://github.com/lost-marble/Audire/releases). Audire keeps its database, settings, covers, and playback progress in its own Android app storage.

## Build and run

Set up JDK 25 and Android SDK Platform 37. In Android Studio, select the `freeDebug` variant and run it on an Android device or emulator. To build the APK and run unit tests from the project root, use these commands.

```sh
./gradlew :app:assembleFreeDebug
./gradlew audireUnitTest
```

To try a multi-file audiobook, copy its folder to the device, choose **Add content → Folder** in Audire, and select **Single book** when prompted.

Local builds use Android debug signing by default. Maintainers can build and publish the production APK using the [release workflow and checklist](RELEASING.md).

## Privacy

Audire stores library metadata, playback positions, bookmarks, and listening history on your device. It can also write statistics and cover images to the audiobook folder you selected. Anyone with access to that folder can read those exports. If you sync the folder with another service, that service may receive them.

Online cover and book detail searches send search terms such as a book title or author to external providers. The free build excludes analytics. Builds with analytics offer a consent choice during setup.

## Contributing

Bug reports, feature ideas, translations, and code contributions are welcome. See [Architecture](ARCHITECTURE.md) for the module layout.

## License and credits

Audire is licensed under the [GNU General Public License version 3](LICENSE.md).

Audire builds on work by [mryx007](https://github.com/mryx007), Paul Woitaschek, and the contributors to [Voice Audiobook Player](https://github.com/PaulWoitaschek/Voice). Thank you to everyone who contributed to these projects.
