package com.hospital.model.billing;

import com.hospital.exception.InvalidPaymentException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Invoice {
    private final String id;
    private final List<InvoiceItem> items=new ArrayList<>();
    private final List<Payment> payments=new ArrayList<>();
    private DiscountPolicy discount=new NoDiscount();
    public Invoice(String id){
        this.id=Objects.requireNonNull(id);}
    public String getId(){
        return id;}
    public synchronized void addItem(InvoiceItem i){
        if(getPaidAmount().signum()>0)
            throw new IllegalStateException("Cannot edit a paid invoice");
        items.add(i);}
    public List<InvoiceItem> getItems(){return List.copyOf(items);}
    public synchronized void applyDiscount(DiscountPolicy d){
        Objects.requireNonNull(d);
        if(getPaidAmount().compareTo(getSubtotal().subtract(d.calculate(getSubtotal())))>0)
            throw new IllegalStateException("Discount would invalidate payments");discount=d;}
    public BigDecimal getSubtotal(){return items.stream().map(InvoiceItem::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add);}
    public BigDecimal getDiscountAmount(){return discount.calculate(getSubtotal()).min(getSubtotal());}
    public BigDecimal getTotal(){return getSubtotal().subtract(getDiscountAmount()).setScale(2,RoundingMode.HALF_UP);}
    public synchronized BigDecimal getPaidAmount(){return payments.stream().map(Payment::amount).reduce(BigDecimal.ZERO,BigDecimal::add);}
    public synchronized BigDecimal getRemainingBalance(){return getTotal().subtract(getPaidAmount()).max(BigDecimal.ZERO);}
    public synchronized InvoiceStatus getStatus(){return getRemainingBalance().signum()==0?InvoiceStatus.PAID:getPaidAmount().signum()==0?InvoiceStatus.UNPAID:InvoiceStatus.PARTIALLY_PAID;} public synchronized void recordPayment(Payment p){if(p.amount().compareTo(getRemainingBalance())>0)throw new InvalidPaymentException("Payment exceeds remaining balance");payments.add(p);} public List<Payment> getPaymentHistory(){return List.copyOf(payments);} }
