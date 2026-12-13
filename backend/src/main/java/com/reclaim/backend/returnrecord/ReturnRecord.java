package com.reclaim.backend.returnrecord;

import com.reclaim.backend.founditem.FoundItem;
import com.reclaim.backend.inquiry.Inquiry;
import com.reclaim.backend.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "return_records")
public class ReturnRecord {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(optional = false)
	@JoinColumn(name = "item_id")
	private FoundItem item;

	@OneToOne(optional = false)
	@JoinColumn(name = "inquiry_id")
	private Inquiry inquiry;

	@ManyToOne(optional = false)
	@JoinColumn(name = "completed_by")
	private User completedBy;

	@Column(nullable = false)
	private String verificationNotes;

	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private Instant returnedAt;

	protected ReturnRecord() {
	}

	public ReturnRecord(FoundItem item, Inquiry inquiry, User completedBy, String verificationNotes) {
		this.item = item;
		this.inquiry = inquiry;
		this.completedBy = completedBy;
		this.verificationNotes = verificationNotes;
	}

	public Long getId() {
		return id;
	}

	public FoundItem getItem() {
		return item;
	}

	public Inquiry getInquiry() {
		return inquiry;
	}

	public User getCompletedBy() {
		return completedBy;
	}

	public String getVerificationNotes() {
		return verificationNotes;
	}

	public Instant getReturnedAt() {
		return returnedAt;
	}

}
