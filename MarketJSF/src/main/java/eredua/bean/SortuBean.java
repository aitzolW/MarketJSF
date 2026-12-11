package eredua.bean;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.List;

import org.primefaces.model.file.UploadedFile;

import configuration.Config;
import configuration.UtilDate;
import domain.Sale;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("sortu")
@RequestScoped
public class SortuBean {

	private String titulua;
	private String deskribapena;
	private float prezioa;
	private String egoera = Config.EGOERAK.get(0);
	private Date data = new Date();
	private UploadedFile irudia;

	@Inject
	private SaioaBean saioa;

	public void sortu() {
		String mezua;
		if (titulua == null || titulua.isBlank() || deskribapena == null || deskribapena.isBlank() || prezioa <= 0) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Eremu guztiak bete behar dira", null));
			return;
		}
		if (!saioa.isLogeatuta()) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage("Saioa hasi behar duzu eskaintza sortzeko"));
			return;
		}
		try {
			File fitxategia = gordeIrudia();
			Sale sale = FacadeBean.getBusinessLogic().createSale(titulua, deskribapena,
					Config.EGOERAK.indexOf(egoera), prezioa, UtilDate.trim(data), saioa.getSaltzaileEmail(), fitxategia);
			mezua = (sale == null) ? "Saltzailea ez da existitzen" : "Eskaintza sortuta";
		} catch (Exception e) {
			mezua = "Errorea: " + e.getMessage();
		}
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(mezua));
	}

	private File gordeIrudia() throws IOException {
		if (irudia == null || irudia.getSize() == 0) {
			return null;
		}
		String izena = Paths.get(irudia.getFileName()).getFileName().toString();
		Files.createDirectories(Config.IRUDI_BIDEA);
		Path helburua = Config.IRUDI_BIDEA.resolve(izena);
		try (InputStream in = irudia.getInputStream()) {
			Files.copy(in, helburua, StandardCopyOption.REPLACE_EXISTING);
		}
		return helburua.toFile();
	}
	
	public List<String> getEgoerak() { return Config.EGOERAK; }
	public String getTitulua() { return titulua; }
	public void setTitulua(String titulua) { this.titulua = titulua; }
	public String getDeskribapena() { return deskribapena; }
	public void setDeskribapena(String deskribapena) { this.deskribapena = deskribapena; }
	public float getPrezioa() { return prezioa; }
	public void setPrezioa(float prezioa) { this.prezioa = prezioa; }
	public String getEgoera() { return egoera; }
	public void setEgoera(String egoera) { this.egoera = egoera; }
	public Date getData() { return data; }
	public void setData(Date data) { this.data = data; }
	public UploadedFile getIrudia() { return irudia; }
	public void setIrudia(UploadedFile irudia) { this.irudia = irudia; }
}