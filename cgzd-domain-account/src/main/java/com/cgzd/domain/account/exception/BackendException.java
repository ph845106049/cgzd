package com.cgzd.domain.account.exception;

import lombok.AllArgsConstructor;

/**
 * @author wangnan
 * @create 2022/3/22
 */
public class BackendException extends  RuntimeException{
    private Integer userId;
    private Integer userDataUuid;
    private String usedDataSource;
    
    /**
     * Constructs a new runtime exception with the specified detail message.
     * The cause is not initialized, and may subsequently be initialized by a
     * call to {@link #initCause}.
     *
     * @param message the detail message. The detail message is saved for
     *                later retrieval by the {@link #getMessage()} method.
     */
    public BackendException(String message, Integer userId, Integer userDataUuid, String usedDataSource) {
        super(message);
        this.userId = userId;
        this.userDataUuid = userDataUuid;
        this.usedDataSource = usedDataSource;
    }
}
