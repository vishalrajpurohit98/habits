package com.actionables.personaltracker.app;

import android.content.Context;
import android.view.View;
import android.widget.RemoteViews;

import java.util.List;

/**
 * HABIT CHECK-IN widget (Momentum stark): today's habits as a scrollable list.
 * Box on the right = check in (+1 for count habits, tap again on a done habit to undo);
 * name = open that habit in the app. Header shows done / due and a progress bar.
 */
public class CheckInWidget extends BaseWidget {

    @Override protected boolean hasList() { return true; }

    @Override protected RemoteViews render(Context ctx, WidgetStore st, int id, int bucket) {
        RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.widget_checkin);
        v.setRemoteAdapter(R.id.list, WidgetHub.listService(ctx, id, "checkin"));
        v.setEmptyView(R.id.list, R.id.empty);
        v.setPendingIntentTemplate(R.id.list, WidgetHub.listTemplate(ctx, id));
        v.setOnClickPendingIntent(R.id.ci_head, WidgetHub.openAppDeep(ctx, "tab", "pgHabits"));

        List<WidgetStore.HabitRow> rows = st.habitsToday();
        int done = 0;
        for (WidgetStore.HabitRow r : rows) if (r.done) done++;
        int pct = rows.isEmpty() ? 0 : Math.round(done * 100f / rows.size());
        v.setTextViewText(R.id.ci_sub, rows.isEmpty() ? "" : done + " / " + rows.size() + " done");
        v.setTextViewText(R.id.ci_pct, rows.isEmpty() ? "" : pct + "%");
        v.setProgressBar(R.id.ci_bar, 100, pct, false);
        v.setViewVisibility(R.id.ci_bar, rows.isEmpty() ? View.GONE : View.VISIBLE);
        v.setTextViewText(R.id.empty, "No habits due today");
        return v;
    }
}
