package dataAccess;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Date;
import java.util.List;

import configuration.UtilDate;
import domain.Sale;
import domain.Seller;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import exceptions.UserAlreadyExistsException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class HibernateDataAccess {

	private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("market");

	public HibernateDataAccess() {
		EntityManager em = emf.createEntityManager();
		try {
			long sellers = em.createQuery("SELECT COUNT(s) FROM Seller s", Long.class).getSingleResult();
			if (sellers == 0)
				initializeDB();
		} finally {
			em.close();
		}
	}

	public void initializeDB() {
		EntityManager em = emf.createEntityManager();
		try {
			em.getTransaction().begin();
			
			String pass = hash("1234");
			Seller seller1 = new Seller("seller1@gmail.com", "Aitor Fernandez", pass);
			Seller seller2 = new Seller("seller22@gmail.com", "Ane Gaztañaga", pass);
			Seller seller3 = new Seller("seller3@gmail.com", "Test Seller", pass);

			Date today = UtilDate.trim(new Date());

			seller1.addSale("futbol baloia", "oso polita, gutxi erabilita", 1, 2, today, null);
			seller1.addSale("salomon mendiko botak", "44 zenbakia, 3 ateraldi", 2, 2, today, null);
			seller1.addSale("samsung 42\" telebista", "berria, erabili gabe", 0, 1, today, null);

			seller2.addSale("imac 27", "7 urte, dena ondo dabil", 2, 200, today, null);
			seller2.addSale("iphone 17", "oso gutxi erabilita", 1, 400, today, null);
			seller2.addSale("orbea mendiko bizikleta", "29\" 10 urte, mantenua behar du", 2, 225, today, null);
			seller2.addSale("polar kilor erlojua", "Vantage M, ondo dago", 1, 30, today, null);

			seller3.addSale("sukaldeko mahaia", "1.8*0.8, 4 aulkiekin. Prezio finkoa", 2, 45, today, null);

			em.persist(seller1);
			em.persist(seller2);
			em.persist(seller3);

			em.getTransaction().commit();
		} finally {
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			em.close();
		}
	}

	public Sale createSale(String title, String description, int status, float price, Date pubDate,
			String sellerEmail, File file)
			throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {

		if (title == null || description == null || pubDate == null || sellerEmail == null)
			throw new ParamNullException("Parametro guztiak bete behar dira");
		if (pubDate.before(UtilDate.trim(new Date())))
			throw new MustBeLaterThanTodayException("Argitaratze data gaurkoa edo geroagokoa izan behar da");

		EntityManager em = emf.createEntityManager();
		try {
			Seller seller = em.find(Seller.class, sellerEmail);
			if (seller == null)
				return null;
			if (seller.doesSaleExists(title))
				throw new SaleAlreadyExistException("Eskaintza hori dagoeneko existitzen da");

			em.getTransaction().begin();
			Sale sale = seller.addSale(title, description, status, price, pubDate, file);
			em.getTransaction().commit();
			return sale;
		} finally {
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			em.close();
		}
	}

	public List<Sale> getSales(String desc) {
		EntityManager em = emf.createEntityManager();
		try {
			return em.createQuery("SELECT s FROM Sale s WHERE s.title LIKE :desc", Sale.class)
					.setParameter("desc", "%" + desc + "%")
					.getResultList();
		} finally {
			em.close();
		}
	}

	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		EntityManager em = emf.createEntityManager();
		try {
			return em.createQuery("SELECT s FROM Sale s WHERE s.title LIKE :desc AND s.pubDate <= :date",
							Sale.class)
					.setParameter("desc", "%" + desc + "%")
					.setParameter("date", pubDate)
					.getResultList();
		} finally {
			em.close();
		}
	}

	private String hash(String pasahitza) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] bytes = md.digest(pasahitza.getBytes(StandardCharsets.UTF_8));
			StringBuilder sb = new StringBuilder();
			for (byte b : bytes)
				sb.append(String.format("%02x", b));
			return sb.toString();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	public Seller registerSeller(String email, String name, String password) throws ParamNullException, UserAlreadyExistsException {
		if (email == null || email.isBlank() || name == null || name.isBlank() || password == null
				|| password.isBlank())
			throw new ParamNullException("Eremu guztiak bete behar dira");

		EntityManager em = emf.createEntityManager();
		try {
			if (em.find(Seller.class, email) != null)
				throw new UserAlreadyExistsException("Email hori dagoeneko erregistratuta dago");

			em.getTransaction().begin();
			Seller s = new Seller(email, name, hash(password));
			em.persist(s);
			em.getTransaction().commit();
			return s;
		} finally {
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			em.close();
		}
	}

	public Seller login(String email, String password) {
		if (email == null || password == null)
			return null;
		EntityManager em = emf.createEntityManager();
		try {
			Seller s = em.find(Seller.class, email);
			return (s != null && hash(password).equals(s.getPassword())) ? s : null;
		} finally {
			em.close();
		}
	}
	
	public boolean deleteSale(int saleNumber, String sellerEmail) {
		EntityManager em = emf.createEntityManager();
		try {
			Sale sale = em.find(Sale.class, saleNumber);
			if (sale == null || sellerEmail == null || !sellerEmail.equals(sale.getSeller().getEmail()))
				return false;

			em.getTransaction().begin();
			sale.getSeller().getSales().remove(sale);
			em.remove(sale);
			em.getTransaction().commit();
			return true;
		} finally {
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			em.close();
		}
	}
	
	public List<Sale> getSalesBySeller(String sellerEmail) {
		EntityManager em = emf.createEntityManager();
		try {
			return em.createQuery("SELECT s FROM Sale s WHERE s.seller.email = :email ORDER BY s.saleNumber",
							Sale.class)
					.setParameter("email", sellerEmail)
					.getResultList();
		} finally {
			em.close();
		}
	}
	
	public List<Sale> getSalesByStatus(int status, Date pubDate) {
		EntityManager em = emf.createEntityManager();
		try {
			return em.createQuery("SELECT s FROM Sale s WHERE s.status = :status AND s.pubDate <= :date", Sale.class)
					.setParameter("status", status)
					.setParameter("date", pubDate)
					.getResultList();
		} finally {
			em.close();
		}
	}
}
