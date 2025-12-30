/*
 * Eclipse Game Suite (EGS) - Exception Classes
 * 
 * Defines custom exceptions for the EGS API.
 */
package com.egs.core.api.exceptions;

/**
 * Base exception for all EGS-related errors.
 * 
 * <p>This is the root exception class for the Eclipse Game Suite API.
 * All specific EGS exceptions extend from this class, allowing for
 * broad exception handling when appropriate.</p>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public abstract class EGSException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Error code for this exception.
     */
    private final int errorCode;
    
    /**
     * Creates a new exception with a message and error code.
     * 
     * @param message Exception message
     * @param errorCode Error code
     */
    protected EGSException(String message, int errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
    
    /**
     * Creates a new exception with a message, error code, and cause.
     * 
     * @param message Exception message
     * @param errorCode Error code
     * @param cause The underlying cause
     */
    protected EGSException(String message, int errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
    
    /**
     * Returns the error code for this exception.
     * 
     * @return Error code
     */
    public int getErrorCode() {
        return errorCode;
    }
    
    /**
     * Returns the error category for this exception.
     * 
     * @return Error category
     */
    public abstract ErrorCategory getCategory();
    
    /**
     * Error categories for classification.
     */
    public enum ErrorCategory {
        ASSET_LOADING,
        SCENE_MANAGEMENT,
        ECS_ERROR,
        RENDERING,
        PHYSICS,
        IO_ERROR,
        VALIDATION,
        CONFIGURATION,
        SYSTEM_ERROR
    }
}
