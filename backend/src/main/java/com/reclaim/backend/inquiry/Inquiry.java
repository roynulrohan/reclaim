package com.reclaim.backend.inquiry;

import com.reclaim.backend.founditem.FoundItem;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "inquiries")
public class Inquiry {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String itemDescription;

	private LocalDate dateLost;

	@Column(nullable = false)
	private String claimantName;

	@Column(nullable = false)
	private String claimantContact;

	private String notes;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private InquiryStatus status = InquiryStatus.OPEN;

	@ManyToOne
	@JoinColumn(name = "candidate_item_id")
	private FoundItem candidate;

	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	protected Inquiry() {
	}

	public Inquiry(String itemDescription, LocalDate dateLost, String claimantName, String claimantContact,
			String notes) {
		this.itemDescription = itemDescription;
		this.dateLost = dateLost;
		this.claimantName = claimantName;
		this.claimantContact = claimantContact;
		this.notes = notes;
	}

	public Long getId() {
		return id;
	}

	public String getItemDescription() {
		return itemDescription;
	}

	public LocalDate getDateLost() {
		return dateLost;
	}

	public String getClaimantName() {
		return claimantName;
	}

	public String getClaimantContact() {
		return claimantContact;
	}

	public String getNotes() {
		return notes;
	}

	public InquiryStatus getStatus() {
		return status;
	}

	public FoundItem getCandidate() {
		return candidate;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setItemDescription(String itemDescription) {
		this.itemDescription = itemDescription;
	}

	public void setDateLost(LocalDate dateLost) {
		this.dateLost = dateLost;
	}

	public void setClaimantName(String claimantName) {
		this.claimantName = claimantName;
	}

	public void setClaimantContact(String claimantContact) {
		this.claimantContact = claimantContact;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}

	public void linkCandidate(FoundItem item) {
		this.candidate = item;
	}

	public void clearCandidate(String note) {
		this.candidate = null;
		if (note != null && !note.isBlank()) {
			this.notes = (notes == null || notes.isBlank()) ? note : notes + "\n" + note;
		}
	}

	public void close() {
		this.status = InquiryStatus.CLOSED;
	}

}
