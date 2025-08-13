package com.eddtech.services;

import com.eddtech.domain.supplier.Supplier;
import com.eddtech.repository.InMemorySupplierRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SupplierServiceTests {
    @Test
    void add_list_remove_supplier() {
        SupplierService svc = new SupplierService(new InMemorySupplierRepository());
        Supplier s = svc.addSupplier("TestSup", "Kolkata");
        List<Supplier> all = svc.listSuppliers();
        assertEquals(1, all.size());
        assertEquals("TestSup", all.get(0).getName());

        svc.removeSupplier(s.getId());
        assertTrue(svc.listSuppliers().isEmpty());
    }
}
