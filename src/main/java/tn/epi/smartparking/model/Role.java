package tn.epi.smartparking.model;

/**
 * M1 - Human actors with an account (the Visitor has none).
 * An admin has every right of an agent: AdminController extends AgentController.
 */
public enum Role {
    DRIVER, AGENT, ADMIN
}
