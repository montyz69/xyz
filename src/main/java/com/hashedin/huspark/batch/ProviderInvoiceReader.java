package com.hashedin.huspark.batch;

import com.hashedin.huspark.model.InvoiceData;
import com.hashedin.huspark.model.ServiceProvider;
import com.hashedin.huspark.repository.BookingRepository;
import com.hashedin.huspark.repository.PaymentRepository;
import com.hashedin.huspark.repository.ServiceProviderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.List;

@Component
public class ProviderInvoiceReader implements ItemReader<InvoiceData> {

    private static final Logger logger = LoggerFactory.getLogger(ProviderInvoiceReader.class);

    @Autowired
    private ServiceProviderRepository serviceProviderRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    private Iterator<ServiceProvider> providerIterator;
    private LocalDateTime startDate;
    private LocalDateTime endDate;

    public void initializeReader() {
        List<ServiceProvider> providers = serviceProviderRepository.findAll();
        this.providerIterator = providers.iterator();

        LocalDateTime now = LocalDateTime.now();
        this.startDate = now.minusMonths(1).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        this.endDate = now.withDayOfMonth(1).minusDays(1).withHour(23).withMinute(59).withSecond(59);

        logger.info("Initialized invoice reader for {} providers", providers.size());
    }

    @Override
    public InvoiceData read() {
        if (providerIterator == null) {
            initializeReader();
        }

        if (!providerIterator.hasNext()) {
            return null;
        }

        ServiceProvider provider = providerIterator.next();

        Long completedBookings = bookingRepository.countCompletedBookingsByProviderId(provider.getId());
        BigDecimal totalEarnings = paymentRepository.getTotalEarningsByProviderAndDateRange(
                provider.getId(), startDate, endDate);

        InvoiceData invoiceData = new InvoiceData(
                provider.getId(),
                provider.getUser().getName(),
                provider.getCompanyName(),
                provider.getUser().getEmail(),
                completedBookings != null ? completedBookings : 0L,
                totalEarnings != null ? totalEarnings : BigDecimal.ZERO,
                startDate
        );

        logger.info("Read invoice data for provider: {}", provider.getCompanyName());
        return invoiceData;
    }
}