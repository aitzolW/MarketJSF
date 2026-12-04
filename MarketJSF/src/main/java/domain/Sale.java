package domain;

import java.io.File;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

@SuppressWarnings("serial")
@Entity
public class Sale implements Serializable {
	
	@Id
	@GeneratedValue
	private Integer saleNumber;
	private String title;
	@Column(length = 1000)
	private String description;
	private int status;
	private float price;
	@Temporal(TemporalType.TIMESTAMP)
	private Date pubDate;
	private String fileName;

	@ManyToOne
	private Seller seller;

	public Sale() {
		super();
	}

	/**
	 * Only the name of the image file is stored. The image itself is saved in the
	 * images directory by the presentation layer (SortuBean).
	 */
	public Sale(String title, String description, int status, float price, Date pubDate, File file, Seller seller) {
		super();
		this.title = title;
		this.description = description;
		this.status = status;
		this.price = price;
		this.pubDate = pubDate;
		if (file != null) {
			this.fileName = file.getName();
		}
		this.seller = seller;
	}

	public Integer getSaleNumber() {
		return saleNumber;
	}

	public void setSaleNumber(Integer saleNumber) {
		this.saleNumber = saleNumber;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
	}

	public float getPrice() {
		return price;
	}

	public void setPrice(float price) {
		this.price = price;
	}

	public Date getPublicationDate() {
		return pubDate;
	}

	public void setPublicationDate(Date publicationDate) {
		this.pubDate = publicationDate;
	}

	public Seller getSeller() {
		return seller;
	}

	public void setSeller(Seller seller) {
		this.seller = seller;
	}

	public String getFile() {
		return fileName;
	}

	public String toString() {
		return saleNumber + ";" + title + ";" + price;
	}

}
