package dev.mps.domain.pharmacy.service;

import dev.mps.common.init.AbstractInitLoader;
import dev.mps.domain.pharmacy.dto.PharmacyApiItemDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PharmacyInitLoader extends AbstractInitLoader<PharmacyApiItemDto> {

    private static final int PAGE_SIZE = 1000;

    private final PharmacyApiClient apiClient;
    private final PharmacyBatchInserter batchInserter;

    @Override
    protected boolean hasData() {
        return batchInserter.count() > 0;
    }

    @Override
    protected List<PharmacyApiItemDto> fetchItems(int pageNo, int pageSize) {
        return apiClient.fetch(pageNo, pageSize).body().items();
    }

    @Override
    protected void save(List<PharmacyApiItemDto> items) {
        batchInserter.insert(items);
    }

    @Override
    protected int pageSize() {
        return PAGE_SIZE;
    }

    @Override
    protected String name() {
        return "약국";
    }
}
