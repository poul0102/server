package dev.mps.domain.medicine.service;

import dev.mps.common.init.AbstractInitLoader;
import dev.mps.domain.medicine.dto.MedicineApiItemDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicineInitLoader extends AbstractInitLoader<MedicineApiItemDto> {

    private static final int PAGE_SIZE = 100;

    private final MedicineApiClient apiClient;
    private final MedicineBatchInserter batchInserter;

    @Override
    protected boolean hasData() {
        return batchInserter.count() > 0;
    }

    @Override
    protected List<MedicineApiItemDto> fetchItems(int pageNo, int pageSize) {
        return apiClient.fetch(pageNo, pageSize).body().items();
    }

    @Override
    protected void save(List<MedicineApiItemDto> items) {
        batchInserter.insert(items);
    }

    @Override
    protected int pageSize() {
        return PAGE_SIZE;
    }

    @Override
    protected String name() {
        return "의약품";
    }
}
