package com.clock.tomato.config;

import com.clock.tomato.pojo.po.FocusDuration;
import com.clock.tomato.pojo.po.FocusTag;
import com.clock.tomato.repository.FocusDurationRepository;
import com.clock.tomato.repository.FocusTagRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 初始化系统预设标签和时长，仅当数据库中没有时插入。
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final FocusTagRepository tagRepository;
    private final FocusDurationRepository durationRepository;

    public DataInitializer(FocusTagRepository tagRepository,
                           FocusDurationRepository durationRepository) {
        this.tagRepository = tagRepository;
        this.durationRepository = durationRepository;
    }

    @Override
    public void run(String... args) {
        initSystemTags();
        initSystemDurations();
    }

    private void initSystemTags() {
        if (!tagRepository.findByIsDefaultAndDeleted(1, 0).isEmpty()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        tagRepository.save(createTag("学习", "#FF9800", now));
        tagRepository.save(createTag("工作", "#2196F3", now));
        tagRepository.save(createTag("阅读", "#4CAF50", now));
        tagRepository.save(createTag("冥想", "#9C27B0", now));
    }

    private void initSystemDurations() {
        if (!durationRepository.findByUserIdOrIsDefault(null, 1).isEmpty()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        durationRepository.save(createDuration(15, 1, now));
        durationRepository.save(createDuration(25, 1, now));
        durationRepository.save(createDuration(45, 0, now));
        durationRepository.save(createDuration(60, 0, now));
        durationRepository.save(createDuration(90, 0, now));
    }

    private FocusTag createTag(String name, String color, LocalDateTime now) {
        FocusTag tag = new FocusTag();
        tag.setName(name);
        tag.setColor(color);
        tag.setIsDefault(1);
        tag.setCreatedTime(now);
        return tag;
    }

    private FocusDuration createDuration(int duration, int isFrequent, LocalDateTime now) {
        FocusDuration d = new FocusDuration();
        d.setDuration(duration);
        d.setIsDefault(1);
        d.setIsFrequent(isFrequent);
        d.setCreatedTime(now);
        return d;
    }
}
