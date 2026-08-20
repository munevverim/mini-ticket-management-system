package com.essa.ticket_management.sla.domain;

public enum SlaOperationalState {
    //Sla hedef süreyi aştı
    BREACHED,
    //Warning  eşiğe ulaştı
    WARNING,
    //Normal şekilde devam ediyor
    ON_TRACK,
    //Hedef içinde tamamlandı
    MET,
    //kRİTİK EŞİĞE ULAŞTI
    CRITICAL
}
