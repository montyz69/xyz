package com.hashedin.huspark.batch;

import com.hashedin.huspark.model.InvoiceData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

@Component
public class InvoiceWriter implements ItemWriter<InvoiceData> {

    private static final Logger logger = LoggerFactory.getLogger(InvoiceWriter.class);

    @Override
    public void write(Chunk<? extends InvoiceData> chunk) {
        logger.info("Writing {} invoices", chunk.size());

        for (InvoiceData invoice : chunk) {
            sendInvoiceEmail(invoice);
        }
    }

    private void sendInvoiceEmail(InvoiceData invoice) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy");
        String monthYear = invoice.getInvoiceMonth().format(formatter);

        logger.info("EMAIL SENT: Invoice for {} - {}", monthYear, invoice.getCompanyName());
        logger.info("To: {}", invoice.getEmail());
        logger.info("Subject: Monthly Invoice - {}", monthYear);
        logger.info("Body: Dear {}, \n" +
                        "Here is your monthly invoice summary for {}:\n" +
                        "Completed Bookings: {}\n" +
                        "Total Earnings: ${}\n" +
                        "Thank you for your service!\n" +
                        "Best regards,\nServiceNest Team",
                invoice.getProviderName(), monthYear,
                invoice.getCompletedBookings(), invoice.getTotalEarnings());
    }
}