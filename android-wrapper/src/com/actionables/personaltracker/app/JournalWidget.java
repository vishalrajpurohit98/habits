package com.actionables.personaltracker.app;

import android.content.Context;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * JOURNAL widget (Momentum stark): log today's mood with one tap (tap it again to clear),
 * "Quick note" saves a journal entry from a small popup without opening the app,
 * "Write entry" opens the full editor, and the latest entry is shown underneath.
 */
public class JournalWidget extends BaseWidget {

    static final int[] M = {R.id.jm0, R.id.jm1, R.id.jm2, R.id.jm3, R.id.jm4, R.id.jm5, R.id.jm6};

    @Override protected RemoteViews render(Context ctx, WidgetStore st, int id, int bucket) {
        RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.widget_journal);
        String today = WidgetStore.today();

        /* mood row: direct logging, no app launch */
        int cur = st.moodOf(today);
        for (int i = 0; i < M.length; i++) {
            v.setTextViewText(M[i], WidgetStore.MOOD_EMOJI[i]);
            v.setInt(M[i], "setBackgroundResource", i == cur ? R.drawable.mbw_mood_sel : 0);
            v.setOnClickPendingIntent(M[i], WidgetHub.broadcast(ctx, WidgetActionReceiver.SET_MOOD, id, "mood", String.valueOf(i)));
        }
        v.setTextViewText(R.id.jw_mood, cur >= 0 ? "Today: " + WidgetStore.MOOD_LABEL[cur] + "  \u00b7  tap again to clear" : "Tap an emoji to log today\u2019s mood");

        /* entries: today's count + the most recent one */
        JSONArray jr = st.arr("jr");
        int todayCount = 0; JSONObject last = null; String lastKey = "";
        for (int i = 0; i < jr.length(); i++) {
            JSONObject e = jr.optJSONObject(i); if (e == null) continue;
            String d = e.optString("date", ""), t = e.optString("time", "");
            if (today.equals(d)) todayCount++;
            String key = d + " " + t;
            if (key.compareTo(lastKey) > 0) { lastKey = key; last = e; }
        }
        v.setTextViewText(R.id.jw_count, todayCount == 0 ? "No entry today" : todayCount + (todayCount == 1 ? " entry today" : " entries today"));

        v.setOnClickPendingIntent(R.id.jw_note, WidgetHub.popup(ctx, WidgetDialogActivity.A_JOURNAL, id));
        v.setOnClickPendingIntent(R.id.jw_write, WidgetHub.openAppDeep(ctx, "addJournal", "1"));
        v.setOnClickPendingIntent(R.id.jw_head, WidgetHub.openAppDeep(ctx, "tab", "pgJr"));

        boolean roomy = WidgetHub.rows(ctx, id) >= 3;
        if (last != null && roomy) {
            String title = last.optString("title", "").trim();
            String text = plain(last.optString("content", ""));
            if (title.isEmpty()) title = text.length() > 40 ? text.substring(0, 40) + "\u2026" : (text.isEmpty() ? "Untitled entry" : text);
            String when = last.optString("date", "");
            v.setTextViewText(R.id.jw_last_t, title);
            v.setTextViewText(R.id.jw_last_m, (today.equals(when) ? "Today" : when) + (text.isEmpty() ? "" : "  \u00b7  " + text));
            v.setViewVisibility(R.id.jw_last, View.VISIBLE);
            String jid = last.optString("id", "");
            v.setOnClickPendingIntent(R.id.jw_last, jid.isEmpty() ? WidgetHub.openAppDeep(ctx, "tab", "pgJr") : WidgetHub.openAppDeep(ctx, "openJournal", jid));
        } else {
            v.setViewVisibility(R.id.jw_last, View.GONE);
        }
        v.setViewVisibility(R.id.jw_q, WidgetHub.rows(ctx, id) >= 2 ? View.VISIBLE : View.GONE);
        return v;
    }

    static String plain(String html) {
        String s = html.replaceAll("(?i)<br\\s*/?>", " ").replaceAll("(?i)</p>", " ").replaceAll("<[^>]+>", "")
                .replace("&nbsp;", " ").replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"");
        return s.replaceAll("\\s+", " ").trim();
    }
}
