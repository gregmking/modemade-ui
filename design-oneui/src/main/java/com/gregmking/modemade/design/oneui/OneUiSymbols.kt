package com.gregmking.modemade.design.oneui

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import com.gregmking.modemade.design.api.UiSymbol

/** Thin round strokes, drawn for Modemade. Only Back and the chevron turn around in a right-to-left language. */
@Composable
internal fun OneUiSymbol(symbol: UiSymbol, description: String? = null, modifier: Modifier = Modifier, tint: Color = LocalOneUiInk.current) {
    val resource = when (symbol) {
        UiSymbol.Albums, UiSymbol.AlbumsSelected -> R.drawable.modemade_s_album
        UiSymbol.Artists, UiSymbol.ArtistsSelected -> R.drawable.modemade_s_person
        UiSymbol.Songs, UiSymbol.SongsSelected -> R.drawable.modemade_s_note
        UiSymbol.Playlists, UiSymbol.PlaylistsSelected -> R.drawable.modemade_s_playlist
        UiSymbol.Podcast, UiSymbol.Mic -> R.drawable.modemade_s_mic
        UiSymbol.Shows, UiSymbol.ShowsSelected, UiSymbol.Grid -> R.drawable.modemade_s_grid
        UiSymbol.New, UiSymbol.NewSelected -> R.drawable.modemade_s_new
        UiSymbol.History, UiSymbol.HistorySelected -> R.drawable.modemade_s_clock
        UiSymbol.Search -> R.drawable.modemade_s_search
        UiSymbol.Settings -> R.drawable.modemade_s_settings
        UiSymbol.Palette -> R.drawable.modemade_s_palette
        UiSymbol.Back -> R.drawable.modemade_s_back
        UiSymbol.ChevronRight -> R.drawable.modemade_s_chevron_right
        UiSymbol.More -> R.drawable.modemade_s_more
        UiSymbol.List, UiSymbol.Chapters -> R.drawable.modemade_s_chapters
        UiSymbol.Play -> R.drawable.modemade_s_play
        UiSymbol.Pause -> R.drawable.modemade_s_pause
        UiSymbol.Shuffle -> R.drawable.modemade_s_shuffle
        UiSymbol.Previous -> R.drawable.modemade_s_previous
        UiSymbol.Next -> R.drawable.modemade_s_next
        UiSymbol.Like -> R.drawable.modemade_s_heart
        UiSymbol.LikeFilled -> R.drawable.modemade_s_heart_filled
        UiSymbol.Repeat -> R.drawable.modemade_s_repeat
        UiSymbol.RepeatOne -> R.drawable.modemade_s_repeat_one
        UiSymbol.Queue, UiSymbol.UpNext -> R.drawable.modemade_s_queue
        UiSymbol.Output -> R.drawable.modemade_s_output
        UiSymbol.Timer -> R.drawable.modemade_s_timer
        UiSymbol.Down -> R.drawable.modemade_s_down
        UiSymbol.Lyrics, UiSymbol.Transcript -> R.drawable.modemade_s_lyrics
        UiSymbol.Download -> R.drawable.modemade_s_download
        UiSymbol.Downloaded -> R.drawable.modemade_s_downloaded
        UiSymbol.Bookmark -> R.drawable.modemade_s_bookmark
        UiSymbol.BookmarkFilled -> R.drawable.modemade_s_bookmark_filled
        UiSymbol.Info -> R.drawable.modemade_s_info
        UiSymbol.Check -> R.drawable.modemade_s_check
        UiSymbol.Close -> R.drawable.modemade_s_close
        UiSymbol.SkipBack -> R.drawable.modemade_s_skip_back
        UiSymbol.SkipForward -> R.drawable.modemade_s_skip_forward
        UiSymbol.Volume -> R.drawable.modemade_s_volume
        UiSymbol.Sort -> R.drawable.modemade_s_sort
        UiSymbol.Add -> R.drawable.modemade_s_add
        UiSymbol.Headphones -> R.drawable.modemade_s_headphones
        UiSymbol.Folder -> R.drawable.modemade_s_folder
        UiSymbol.Video -> R.drawable.modemade_s_video
        UiSymbol.Cast -> R.drawable.modemade_s_cast
        UiSymbol.PlaylistsAdd -> R.drawable.modemade_s_queue_add
        UiSymbol.Equalizer -> R.drawable.modemade_s_equalizer
        UiSymbol.Remove -> R.drawable.modemade_s_remove
        UiSymbol.Muted -> R.drawable.modemade_s_muted
        UiSymbol.Share -> R.drawable.modemade_s_share
        UiSymbol.Delete -> R.drawable.modemade_s_delete
        UiSymbol.OpenLink -> R.drawable.modemade_s_open_link
        UiSymbol.QueueRemove -> R.drawable.modemade_s_queue_remove
        UiSymbol.DragHandle -> R.drawable.modemade_s_drag
        UiSymbol.Refresh -> R.drawable.modemade_s_refresh
        UiSymbol.Fullscreen -> R.drawable.modemade_s_fullscreen
        UiSymbol.FullscreenExit -> R.drawable.modemade_s_fullscreen_exit
        UiSymbol.Copy -> R.drawable.modemade_s_copy
        UiSymbol.Key -> R.drawable.modemade_s_key
        UiSymbol.Shield -> R.drawable.modemade_s_shield
        UiSymbol.Keyboard -> R.drawable.modemade_s_keyboard
        UiSymbol.Undo -> R.drawable.modemade_s_undo
        UiSymbol.Edit -> R.drawable.modemade_s_edit
        UiSymbol.Link -> R.drawable.modemade_s_link
        UiSymbol.Send -> R.drawable.modemade_s_send
        UiSymbol.Photo -> R.drawable.modemade_s_image
        UiSymbol.File -> R.drawable.modemade_s_file
        UiSymbol.Screen -> R.drawable.modemade_s_phone
        UiSymbol.Sites -> R.drawable.modemade_s_globe
        UiSymbol.Archive -> R.drawable.modemade_s_archive
        UiSymbol.MarkAllRead -> R.drawable.modemade_s_mark_all_read
        UiSymbol.TextSettings -> R.drawable.modemade_s_text_settings
        UiSymbol.Notify -> R.drawable.modemade_s_bell
    }
    Image(painterResource(resource), description, modifier, colorFilter = ColorFilter.tint(tint))
}
