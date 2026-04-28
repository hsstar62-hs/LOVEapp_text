package com.example.a428text.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.example.a428text.LoveStationApp;
import com.example.a428text.model.entity.Anniversary;
import com.example.a428text.model.repository.AppRepository;

import java.util.Calendar;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class AnniversaryViewModel extends AndroidViewModel {

    private final AppRepository repo;
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA);

    public AnniversaryViewModel(@NonNull Application application) {
        super(application);
        repo = ((LoveStationApp) application).getRepository();
    }

    public LiveData<List<Anniversary>> items(long userId) {
        return repo.anniversaries(userId);
    }

    public LiveData<CountdownUi> countdown(long userId) {
        MediatorLiveData<CountdownUi> out = new MediatorLiveData<>();
        LiveData<List<Anniversary>> src = repo.anniversaries(userId);
        out.addSource(src, list -> {
            if (list == null || list.isEmpty()) {
                out.setValue(new CountdownUi("开始记录", "还没有纪念日", "点右下角 + 添加一个吧"));
                return;
            }
            long now = System.currentTimeMillis();
            Anniversary next = null;
            long nextMillis = Long.MAX_VALUE;

            for (Anniversary a : list) {
                long candidate = nextOccurrenceMillis(a.getDateMillis(), now);
                if (candidate < nextMillis) {
                    nextMillis = candidate;
                    next = a;
                }
            }

            if (next == null || nextMillis == Long.MAX_VALUE) {
                out.setValue(new CountdownUi("提示", "暂无可计算的纪念日", "请添加一个纪念日"));
                return;
            }

            long days = daysUntil(nextMillis, now);
            String tag;
            if (days == 0) {
                tag = "就是今天";
            } else if (days <= 7) {
                tag = "即将到来";
            } else {
                tag = "下一次";
            }

            String title = "「" + next.getTitle() + "」还有 " + days + " 天";
            String subtitle = "下一次："
                    + sdf.format(new java.util.Date(nextMillis))
                    + "  ·  记录日："
                    + sdf.format(new java.util.Date(next.getDateMillis()));
            out.setValue(new CountdownUi(tag, title, subtitle));
        });
        return out;
    }

    private static long nextOccurrenceMillis(long originalDateMillis, long nowMillis) {
        Calendar now = Calendar.getInstance();
        now.setTimeInMillis(nowMillis);

        Calendar original = Calendar.getInstance();
        original.setTimeInMillis(originalDateMillis);

        Calendar next = Calendar.getInstance();
        next.set(Calendar.YEAR, now.get(Calendar.YEAR));
        next.set(Calendar.MONTH, original.get(Calendar.MONTH));
        next.set(Calendar.DAY_OF_MONTH, original.get(Calendar.DAY_OF_MONTH));
        next.set(Calendar.HOUR_OF_DAY, 0);
        next.set(Calendar.MINUTE, 0);
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);

        if (next.getTimeInMillis() < startOfDayMillis(nowMillis)) {
            next.add(Calendar.YEAR, 1);
        }
        return next.getTimeInMillis();
    }

    private static long startOfDayMillis(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    private static long daysUntil(long targetMillis, long nowMillis) {
        long today = startOfDayMillis(nowMillis);
        long target = startOfDayMillis(targetMillis);
        long diff = target - today;
        return Math.max(0, diff / 86400000L);
    }

    public void add(long userId, String title, long dateMillis) {
        repo.insertAnniversary(new Anniversary(userId, title, dateMillis));
    }

    public void remove(Anniversary a) {
        repo.deleteAnniversary(a);
    }
}
