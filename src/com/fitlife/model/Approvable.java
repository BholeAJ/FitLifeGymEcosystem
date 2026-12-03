package com.fitlife.model;

import com.fitlife.model.enums.RequestStatus;

/**
 * Behaviour shared by everything that an administrator or specialist can
 * approve, reject or complete.
 *
 * <p>Implemented by {@link WorkRequest}, which lets the UI treat every one of
 * the five request subclasses through the same interface.</p>
 *
 * @author INFO5100 Final Project
 */
public interface Approvable {

    /**
     * @return the current workflow state
     */
    RequestStatus getStatus();

    /**
     * Moves the item into {@link RequestStatus#APPROVED}.
     *
     * @param resolution   note explaining the decision
     * @param actorUserId  the user id of the approver
     */
    void approve(String resolution, int actorUserId);

    /**
     * Moves the item into {@link RequestStatus#REJECTED}.
     *
     * @param reason       note explaining the decision
     * @param actorUserId  the user id of the approver
     */
    void reject(String reason, int actorUserId);

    /**
     * Marks the work as finished.
     *
     * @param resolution   note describing the outcome
     * @param actorUserId  the user id of the person who did the work
     */
    void complete(String resolution, int actorUserId);

    /**
     * @return {@code true} when the item is still open and can be actioned
     */
    default boolean isActionable() {
        return getStatus() != null && getStatus().isOpen();
    }
}
