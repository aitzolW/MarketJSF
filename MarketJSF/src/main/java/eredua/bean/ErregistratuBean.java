package eredua.bean;

import exceptions.ParamNullException;
import exceptions.UserAlreadyExistsException;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

@Named("erregistratu")
@RequestScoped
public class ErregistratuBean {

	private String izena;
	private String email;
	private String pasahitza;
	private String pasahitza2;

	public String erregistratu() {
		FacesContext ctx = FacesContext.getCurrentInstance();
		if (pasahitza == null || !pasahitza.equals(pasahitza2)) {
			ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Pasahitzak ez datoz bat", null));
			return null;
		}
		try {
			FacadeBean.getBusinessLogic().registerSeller(email, izena, pasahitza);
		} catch (ParamNullException | UserAlreadyExistsException e) {
			ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
			return null;
		}
		ctx.addMessage(null, new FacesMessage("Erregistratuta! Orain saioa has dezakezu"));
		ctx.getExternalContext().getFlash().setKeepMessages(true);
		return "SaioaHasi?faces-redirect=true";
	}

	public String getIzena() { return izena; }
	public void setIzena(String izena) { this.izena = izena; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getPasahitza() { return pasahitza; }
	public void setPasahitza(String pasahitza) { this.pasahitza = pasahitza; }
	public String getPasahitza2() { return pasahitza2; }
	public void setPasahitza2(String pasahitza2) { this.pasahitza2 = pasahitza2; }
}
