package eredua.bean;

import java.util.ArrayList;
import java.util.List;

import domain.Sale;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("nireak")
@RequestScoped
public class NireEskaintzakBean {

	@Inject
	private SaioaBean saioa;

	private List<Sale> eskaintzak = new ArrayList<>();

	@PostConstruct
	public void kargatu() {
		if (saioa.isLogeatuta()) {
			eskaintzak = FacadeBean.getBusinessLogic().getSalesBySeller(saioa.getSaltzaileEmail());
		}
	}

	public void ezabatu(Sale s) {
		boolean ondo = saioa.isLogeatuta()
				&& FacadeBean.getBusinessLogic().deleteSale(s.getSaleNumber(), saioa.getSaltzaileEmail());
		FacesContext.getCurrentInstance().addMessage(null, ondo
				? new FacesMessage("Eskaintza ezabatuta")
				: new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ezin izan da eskaintza ezabatu", null));
		kargatu();
	}

	public List<Sale> getEskaintzak() {
		return eskaintzak;
	}
}