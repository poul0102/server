package dev.mps.common.init;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;

import java.util.List;

@Slf4j
public abstract class AbstractInitLoader<T> implements ApplicationRunner {

    @Override
    public final void run(ApplicationArguments args) {

        if (hasData()) {
            log.info("{} 데이터 이미 존재. 초기 적재 Skip", name());
            return;
        }

        log.info("{} 데이터 초기 적재 시작", name());

        int pageNo = 1;

        while (true) {
            List<T> items = fetchItems(pageNo, pageSize());

            if (items == null || items.isEmpty()) {
                break;
            }

            save(items);
            pageNo++;
        }

        log.info("{} 데이터 초기 적재 완료", name());
    }

    protected abstract boolean hasData();
    protected abstract List<T> fetchItems(int pageNo, int pageSize);
    protected abstract void save(List<T> items);
    protected abstract int pageSize();
    protected abstract String name();
}
