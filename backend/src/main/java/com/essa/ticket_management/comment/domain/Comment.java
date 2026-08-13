package com.essa.ticket_management.comment.domain;

import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.user.domain.User;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import java.time.Instant;

@Entity
@Table(name="comments")
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access=AccessLevel.PROTECTED)
public class Comment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false)
    @JoinColumn(name="ticket_id",nullable=false)
    private Ticket ticket;
    @ManyToOne(fetch=FetchType.LAZY,optional=false)
    @JoinColumn(name="user_id",nullable=false)
    private User user;
    @Column(nullable=false,length=2000)
    private String message;
    @CreatedDate
    @Column(name="created_at",nullable=false,updatable=false)
    private Instant createdAt;

    public Comment(Ticket ticket,User user,String message){this.ticket=ticket;this.user=user;this.message=message;}
}
