package com.base.camelcomponents.wiretap;

import lombok.Data;

@Data
public class TransactionDto {

    private String transactionId;
    private String senderAccountId;
    private String recieverAccountId;
    private String amount;
    private String currency;
    private String transactionDate;

}
