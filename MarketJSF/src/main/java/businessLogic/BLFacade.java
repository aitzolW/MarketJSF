package businessLogic;

import java.io.File;
import java.util.Date;
import java.util.List;

import domain.Sale;
import domain.Seller;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import exceptions.UserAlreadyExistsException;

/**
 * Interface that specifies the business logic.
 */
public interface BLFacade {

	/**
	 * This method creates/adds a product to a seller
	 *
	 * @param title       of the product
	 * @param description of the product
	 * @param status
	 * @param price       selling price
	 * @param pubDate     publication date
	 * @param sellerEmail email of the seller
	 * @param file        image of the product (can be null)
	 * @return Sale
	 */
	public Sale createSale(String title, String description, int status, float price, Date pubDate,
			String sellerEmail, File file)
			throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException;

	/**
	 * This method retrieves the products that contain desc
	 *
	 * @param desc the text to search
	 * @return collection of sales that contain desc
	 */
	public List<Sale> getSales(String desc);

	/**
	 * This method retrieves the products that contain a desc text in a title and the
	 * publicationDate today or before
	 *
	 * @param desc    the text to search
	 * @param pubDate the date of the publication date
	 * @return collection of sales that contain desc and published before pubDate
	 */
	public List<Sale> getPublishedSales(String desc, Date pubDate);

	/**
	 * This method calls the data access to initialize the database with some sellers and
	 * products.
	 */
	public void initializeBD();
	
	public Seller registerSeller(String email, String name, String password) throws ParamNullException, UserAlreadyExistsException;

    public Seller login(String email, String password);
    
    public boolean deleteSale(int saleNumber, String sellerEmail);
    
    public List<Sale> getSalesBySeller(String sellerEmail);
    
    public List<Sale> getSalesByStatus(int status, Date pubDate);

}
