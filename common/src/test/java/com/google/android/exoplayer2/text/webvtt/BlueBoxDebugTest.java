package com.google.android.exoplayer2.text.webvtt;

import com.google.android.exoplayer2.text.Cue;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class BlueBoxDebugTest {
    @Test
    public void dumpCues() throws Exception {
        byte[] bytes = Files.readAllBytes(Paths.get("src/test/resources/bluebox_en.vtt"));
        WebvttSubtitle subtitle = new WebvttDecoder().decode(bytes, bytes.length, false);
        Class<?> styled = Class.forName("com.liskovsoft.smartyoutubetv2.common.exoplayer.other.StyledCaptions");
        Method contains = styled.getDeclaredMethod("containsStyled", List.class);
        Method place = styled.getDeclaredMethod("place", List.class);
        contains.setAccessible(true);
        place.setAccessible(true);
        System.out.println("events=" + subtitle.getEventTimeCount());
        for (long t : new long[] {66_622_000L, 67_500_000L, 69_007_000L}) {
            List<Cue> cues = subtitle.getCues(t);
            System.out.println("== t=" + t + " cues=" + cues.size() + " containsStyled=" + contains.invoke(null, cues));
            for (Cue c : cues) {
                System.out.println("  RAW line=" + c.line + " lineType=" + c.lineType + " lineAnchor=" + c.lineAnchor
                        + " pos=" + c.position + " size=" + c.size + " text=[" + String.valueOf(c.text).replace("\n", "\\n") + "]");
            }
            @SuppressWarnings("unchecked")
            List<Cue> placed = (List<Cue>) place.invoke(null, cues);
            for (Cue c : placed) {
                System.out.println("  PLACED line=" + c.line + " lineType=" + c.lineType + " text=[" + String.valueOf(c.text).replace("\n", "\\n") + "]");
            }
        }
    }
}
