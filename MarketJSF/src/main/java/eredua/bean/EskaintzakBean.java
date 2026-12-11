package eredua.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import businessLogic.BLFacade;
import configuration.Config;
import configuration.UtilDate;
import domain.Sale;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;

import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;

@Named("eskaintzak")
@SessionScoped
public class EskaintzakBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private String bilatzekoTestua = "";
	private List<Sale> eskaintzak = new ArrayList<Sale>();
	
	private Sale hautatua;

	public String getBilatzekoTestua() {
		return bilatzekoTestua;
	}

	public void setBilatzekoTestua(String bilatzekoTestua) {
		this.bilatzekoTestua = bilatzekoTestua;
	}

	public List<Sale> getEskaintzak() {
		return eskaintzak;
	}
	
	public Sale getHautatua() {
		return hautatua;
	}
	
	public void setHautatua(Sale hautatua) {
		this.hautatua = hautatua;
	}

	public String getEgoeraTestua() {
		int s = hautatua.getStatus();
		return (s >= 0 && s < Config.EGOERAK.size()) ? Config.EGOERAK.get(s) : "Ezezaguna";
	}
	
	public void bilatu() {
		Date gaur = UtilDate.trim(new Date());
		String testua = (bilatzekoTestua == null) ? "" : bilatzekoTestua;
		BLFacade facadeBL = FacadeBean.getBusinessLogic();
		if (facadeBL == null) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Negozioaren logika ez da sortu", null));
			return;
		}
		eskaintzak = facadeBL.getPublishedSales(testua, gaur);
		if (eskaintzak.isEmpty()) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage("Ez daude eskaintzak"));
		}
	}
	
	public String aukeratu(Sale s) {
		this.hautatua = s;
		return "EskaintzaIkusi?faces-redirect=true";
	}
	
	public boolean isIrudiaDago() {
		return hautatua != null && hautatua.getFile() != null && !hautatua.getFile().isEmpty()
				&& Files.exists(Config.IRUDI_BIDEA.resolve(hautatua.getFile()));
	}

	public StreamedContent getIrudia() {
		if (!isIrudiaDago()) {
			return null;
		}
		try {
			byte[] bytes = Files.readAllBytes(Config.IRUDI_BIDEA.resolve(hautatua.getFile()));
			return DefaultStreamedContent.builder()
					.contentType("image/png")
					.stream(() -> new ByteArrayInputStream(bytes))
					.build();
		} catch (IOException e) {
			return null;
		}
	}
}