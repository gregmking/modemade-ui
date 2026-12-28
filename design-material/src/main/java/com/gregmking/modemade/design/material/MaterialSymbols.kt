package com.gregmking.modemade.design.material

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.gregmking.modemade.design.api.UiSymbol

/** Rounded Material Symbols; original source license/provenance in NOTICES.md. */
@Composable
fun MaterialSymbol(symbol: UiSymbol, description: String? = null, modifier: Modifier = Modifier) {
    val resource = when (symbol) {
        UiSymbol.Albums -> R.drawable.modemade_ic_album
        UiSymbol.AlbumsSelected -> R.drawable.modemade_ic_album_fill
        UiSymbol.Artists -> R.drawable.modemade_ic_person
        UiSymbol.ArtistsSelected -> R.drawable.modemade_ic_person_fill
        UiSymbol.Songs -> R.drawable.modemade_ic_music_note
        UiSymbol.SongsSelected -> R.drawable.modemade_ic_music_note_fill
        UiSymbol.Playlists -> R.drawable.modemade_ic_queue_music
        UiSymbol.PlaylistsSelected -> R.drawable.modemade_ic_queue_music_filled
        UiSymbol.Shows -> R.drawable.modemade_ic_grid_view
        UiSymbol.ShowsSelected -> R.drawable.modemade_ic_grid_view_fill
        UiSymbol.New -> R.drawable.modemade_ic_inbox
        UiSymbol.NewSelected -> R.drawable.modemade_ic_inbox_fill
        UiSymbol.History -> R.drawable.modemade_ic_history
        UiSymbol.HistorySelected -> R.drawable.modemade_ic_history_fill
        UiSymbol.Search -> R.drawable.modemade_ic_search
        UiSymbol.Settings -> R.drawable.modemade_ic_settings
        UiSymbol.Back -> R.drawable.modemade_ic_arrow_back
        UiSymbol.ChevronRight -> R.drawable.modemade_ic_chevron_right
        UiSymbol.More -> R.drawable.modemade_ic_more_vert
        UiSymbol.Grid -> R.drawable.modemade_ic_grid_view
        UiSymbol.List -> R.drawable.modemade_ic_view_list
        UiSymbol.Play -> R.drawable.modemade_ic_play_arrow_fill
        UiSymbol.Pause -> R.drawable.modemade_ic_pause_fill
        UiSymbol.Shuffle -> R.drawable.modemade_ic_shuffle
        UiSymbol.Previous -> R.drawable.modemade_ic_skip_previous_fill
        UiSymbol.Next -> R.drawable.modemade_ic_skip_next_fill
        UiSymbol.Like -> R.drawable.modemade_ic_favorite
        UiSymbol.LikeFilled -> R.drawable.modemade_ic_favorite_filled
        UiSymbol.Repeat -> R.drawable.modemade_ic_repeat
        UiSymbol.RepeatOne -> R.drawable.modemade_ic_repeat_one
        UiSymbol.Queue -> R.drawable.modemade_ic_queue_music
        UiSymbol.Output -> R.drawable.modemade_ic_mobile_speaker
        UiSymbol.Timer -> R.drawable.modemade_ic_bedtime
        UiSymbol.Down -> R.drawable.modemade_ic_keyboard_arrow_down
        UiSymbol.Lyrics -> R.drawable.modemade_ic_lyrics
        UiSymbol.Download -> R.drawable.modemade_ic_download
        UiSymbol.Downloaded -> R.drawable.modemade_ic_download_done
        UiSymbol.Bookmark -> R.drawable.modemade_ic_bookmark
        UiSymbol.BookmarkFilled -> R.drawable.modemade_ic_bookmark_fill
        UiSymbol.Chapters -> R.drawable.modemade_ic_segment
        UiSymbol.Info -> R.drawable.modemade_ic_info
        UiSymbol.Check -> R.drawable.modemade_ic_check
        UiSymbol.Close -> R.drawable.modemade_ic_close
        UiSymbol.SkipBack -> R.drawable.modemade_ic_skip_back
        UiSymbol.SkipForward -> R.drawable.modemade_ic_skip_forward
        UiSymbol.Volume -> R.drawable.modemade_ic_volume_up
        UiSymbol.Sort -> R.drawable.modemade_ic_sort
        UiSymbol.Add -> R.drawable.modemade_ic_add
        UiSymbol.Headphones -> R.drawable.modemade_ic_headphones
        UiSymbol.Folder -> R.drawable.modemade_ic_folder
        UiSymbol.Video -> R.drawable.modemade_ic_videocam
        UiSymbol.Cast -> R.drawable.modemade_ic_cast_connected
        UiSymbol.PlaylistsAdd -> R.drawable.modemade_ic_playlist_add
        UiSymbol.Equalizer -> R.drawable.modemade_ic_equalizer
    }
    Icon(painterResource(resource), contentDescription = description, modifier = modifier)
}
