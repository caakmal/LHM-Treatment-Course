package lhm.notification;

import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

/** Tests the Bridge: any notice can use any sender. */
public class NotificationTest {
    @Test
    public void senderCanBeChangedWhileRunning() {
        List<String> first = new ArrayList<>();
        List<String> second = new ArrayList<>();
        Notification notice = new CostEstimateNotice((to, text) -> first.add(text), BigDecimal.TEN);
        notice.send("a");
        notice.setSender((to, text) -> second.add(text));
        notice.send("a");
        assertEquals(List.of("Estimated cost: GBP 10"), first);
        assertEquals(first, second);
        assertNotNull(notice.getDateSent());
    }
}
