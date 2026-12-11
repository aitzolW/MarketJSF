package eredua.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import configuration.Config;
import configuration.UtilDate;
import domain.Sale;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.inject.Inject;

@Named("egoeraBilaketa")
@SessionScoped
public class EgoeraBilaketaBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private String egoera = Config.EGOERAK.get(0);
	private List<Sale> emaitzak = new ArrayList<>();
	
	@Inject
	private EskaintzakBean eskaintzakBean;

	public void bilatu() {
		emaitzak = FacadeBean.getBusinessLogic().getSalesByStatus(Config.EGOERAK.indexOf(egoera),
				UtilDate.trim(new Date()));
		if (emaitzak.isEmpty()) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage("Ez daude eskaintzarik egoera horrekin"));
		}
	}
	
	public String aukeratu(Sale s) {
		eskaintzakBean.setHautatua(s);
		return "EgoeraXehetasunak?faces-redirect=true";
	}

	public List<String> getEgoerak() { return Config.EGOERAK; }
	public String getEgoera() { return egoera; }
	public void setEgoera(String egoera) { this.egoera = egoera; }
	public List<Sale> getEmaitzak() { return emaitzak; }
}