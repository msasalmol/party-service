package com.tmf.bss.party.individual;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public class OffsetBasePageRequest implements Pageable {
    private final int offset;
    private final int limit;
    private final Sort sort;

    public OffsetBasePageRequest(int offset, int limit, Sort sort) {
        this.offset = offset;
        this.limit = limit;
        this.sort = sort;
    }

    @Override
    public int getPageNumber() {
        return offset / limit;
    }

    @Override
    public int getPageSize() {
        return this.limit;
    }

    @Override
    public long getOffset() {
        return offset;
    }

    @Override
    public Sort getSort() {
        return this.sort;
    }

    @Override
    public Pageable next() {
        return new OffsetBasePageRequest(this.offset + this.limit, this.limit, this.sort);
    }

    @Override
    public Pageable previousOrFirst() {
        return new OffsetBasePageRequest(Math.max(0, this.offset - this.limit), this.limit, this.sort);
    }

    @Override
    public Pageable first() {
        return new OffsetBasePageRequest(0, this.limit, this.sort);
    }

    @Override
    public Pageable withPage(int pageNumber) {
        return new OffsetBasePageRequest(pageNumber * this.limit, this.limit, this.sort);
    }

    @Override
    public boolean hasPrevious() {
        return this.offset > 0;
    }
}
