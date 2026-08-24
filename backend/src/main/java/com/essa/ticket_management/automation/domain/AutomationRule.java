package com.essa.ticket_management.automation.domain;

import com.essa.ticket_management.shared.persistence.BaseEntity;
import com.essa.ticket_management.user.domain.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * An admin-defined "if trigger fires and conditions hold, run these actions" rule. Conditions and
 * actions are stored pre-serialized (see {@code ConditionNode} / {@code ActionSpec}) so the worker
 * that evaluates them at runtime never depends on this entity's Java shape.
 */
@Entity
@Table(name = "automation_rules")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AutomationRule extends BaseEntity {
    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "trigger_type", nullable = false, length = 40)
    private AutomationTriggerType triggerType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String conditions;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String actions;

    @Column(nullable = false)
    private boolean enabled;

    @Column(nullable = false)
    private int priority;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    public AutomationRule(String name, String description, AutomationTriggerType triggerType,
                          String conditions, String actions, int priority, User createdBy) {
        this.name = name;
        this.description = description;
        this.triggerType = triggerType;
        this.conditions = conditions;
        this.actions = actions;
        this.enabled = true;
        this.priority = priority;
        this.createdBy = createdBy;
    }

    public void update(String name, String description, AutomationTriggerType triggerType,
                       String conditions, String actions, int priority) {
        this.name = name;
        this.description = description;
        this.triggerType = triggerType;
        this.conditions = conditions;
        this.actions = actions;
        this.priority = priority;
    }

    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}
