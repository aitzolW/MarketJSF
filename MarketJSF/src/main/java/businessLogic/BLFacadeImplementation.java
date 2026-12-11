package businessLogic;

import java.io.File;
import java.util.Date;
import java.util.List;

import dataAccess.HibernateDataAccess;
import domain.Sale;
import domain.Seller;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import exceptions.UserAlreadyExistsException;

/**
 * It implements the business logic (Hibernate data access).
 */
public class BLFacadeImplementation implements BLFacade {

	private final HibernateDataAccess dbManager;

	public BLFacadeImplementation(HibernateDataAccess da) {
		System.out.println("Creating BLFacadeImplementation instance with HibernateDataAccess parameter");
		dbManager = da;
	}

	@Override
	public Sale createSale(String title, String description, int status, float price, Date pubDate,
			String sellerEmail, File file)
			throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {
		return dbManager.createSale(title, description, status, price, pubDate, sellerEmail, file);
	}

	@Override
	public List<Sale> getSales(String desc) {
		return dbManager.getSales(desc);
	}

	@Override
	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		return dbManager.getPublishedSales(desc, pubDate);
	}

	@Override
	public void initializeBD() {
		dbManager.initializeDB();
	}
	
	@Override
	public Seller registerSeller(String email, String name, String password) throws ParamNullException, UserAlreadyExistsException {
		return dbManager.registerSeller(email, name, password);
	}

	@Override
	public Seller login(String email, String password) {
		return dbManager.login(email, password);
	}
	
	@Override
	public boolean deleteSale(int saleNumber, String sellerEmail) {
		return dbManager.deleteSale(saleNumber, sellerEmail);
	}
	
	@Override
	public List<Sale> getSalesBySeller(String sellerEmail) {
		return dbManager.getSalesBySeller(sellerEmail);
	}
	
	@Override
	public List<Sale> getSalesByStatus(int status, Date pubDate) {
		return dbManager.getSalesByStatus(status, pubDate);
	}

}
