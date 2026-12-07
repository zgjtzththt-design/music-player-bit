package com.example

import com.example.data.repository.YouTubeMusicRepository
import com.example.data.repository.YouTubeStreamConfig
import org.junit.Assert.*
import org.junit.Test

/**
 * Local unit tests for PixelBeat.
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun extractVideoId_handlesYouTubeMusicAndStandardUrls() {
    assertEquals(
      "zSUQE0JFaMo",
      YouTubeMusicRepository.extractVideoId("https://music.youtube.com/watch?v=zSUQE0JFaMo")
    )
    assertEquals(
      "zSUQE0JFaMo",
      YouTubeMusicRepository.extractVideoId("https://www.youtube.com/watch?v=zSUQE0JFaMo&list=RD123")
    )
    assertEquals(
      "zSUQE0JFaMo",
      YouTubeMusicRepository.extractVideoId("https://youtu.be/zSUQE0JFaMo?si=abc")
    )
    assertEquals(
      "zSUQE0JFaMo",
      YouTubeMusicRepository.extractVideoId("https://www.youtube.com/shorts/zSUQE0JFaMo")
    )
    assertEquals(
      "zSUQE0JFaMo",
      YouTubeMusicRepository.extractVideoId("zSUQE0JFaMo")
    )
    assertNull(YouTubeMusicRepository.extractVideoId("https://example.com/not-a-video"))
  }

  @Test
  fun registerStreamUserAgent_returnsRegisteredAgent() {
    val url = "https://rr1---sn-example.googlevideo.com/videoplayback?id=test123"
    val vrUa = "com.google.android.apps.youtube.vr.oculus/1.65.10"
    YouTubeStreamConfig.registerStreamUserAgent(url, vrUa)
    assertEquals(vrUa, YouTubeStreamConfig.userAgentForUrl(url))
    assertNull(YouTubeStreamConfig.userAgentForUrl("https://example.com/other"))
  }
}
