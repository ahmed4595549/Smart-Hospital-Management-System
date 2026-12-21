package com.hospital.repository;

import com.hospital.exception.PersistenceException;
import com.hospital.model.billing.Invoice;
import com.hospital.model.person.Patient;
import java.util.List;

public interface InvoiceRepository extends Repository<Invoice, String> {
    List<Invoice> findByPatient(Patient patient) throws PersistenceException;
    List<Invoice> findUnpaid() throws PersistenceException;
}
