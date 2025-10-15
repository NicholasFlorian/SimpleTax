package com.example.simpletax.domain;

import java.util.Date;
import java.util.Objects;

public abstract class TaxForm {

    private final String name;
    private final String id;
    private final Date createdAt;

    public TaxForm(String name, String id) {
        this.id = id;
        this.name = name;
        this.createdAt = new Date();
    }

    public String getName() {
        return name;
    }

    public String getId() {
        return id;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        TaxForm taxForm = (TaxForm) o;
        return Objects.equals(name, taxForm.name) && Objects.equals(id, taxForm.id) && Objects.equals(createdAt, taxForm.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, id, createdAt);
    }
}
