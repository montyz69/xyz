package com.hashedin.huspark.batch;

import com.hashedin.huspark.model.InvoiceData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class InvoiceProcessor implements ItemProcessor<InvoiceData, InvoiceData> {

    private static final Logger logger = LoggerFactory.getLogger(InvoiceProcessor.class);

    @Override
    public InvoiceData process(InvoiceData invoiceData) {
        logger.info("Processing invoice for provider: {} - Earnings: {}, Bookings: {}",
                invoiceData.getCompanyName(),
                invoiceData.getTotalEarnings(),
                invoiceData.getCompletedBookings());

        return invoiceData;
    }
}