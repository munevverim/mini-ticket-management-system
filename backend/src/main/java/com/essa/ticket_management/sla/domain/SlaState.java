package com.essa.ticket_management.sla.domain;

public enum SlaState {
    //Sla henüz tamamlanmadı
    PENDING,
    //Sla hedef süre içinde tamamlandı
    MET,
    //Sla hedef süreyi aştı
    BREACHED
}
