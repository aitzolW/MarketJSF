package eredua.bean;

import java.io.Serializable;

import domain.Seller;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

@Named("saioa")
@SessionScoped
public class SaioaBean implements Serializable {

	private static final long serialVersionUID = 1L;

	// formularioko datuak
	private String email;
	private String pasahitza;

	// saioko erabiltzailea
	private String saltzaileEmail;
	private String saltzaileIzena;

	public String hasi() {
		Seller s = FacadeBean.getBusinessLogic().login(email, pasahitza);
		if (s == null) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Email edo pasahitza okerra", null));
			return null;
		}
		saltzaileEmail = s.getEmail();
		saltzaileIzena = s.getName();
		pasahitza = null;
		return "HasieraOrria?faces-redirect=true";
	}

	public String itxi() {
		FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
		return "HasieraOrria?faces-redirect=true";
	}

	public boolean isLogeatuta() {
		return saltzaileEmail != null;
	}

	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getPasahitza() { return pasahitza; }
	public void setPasahitza(String pasahitza) { this.pasahitza = pasahitza; }
	public String getSaltzaileEmail() { return saltzaileEmail; }
	public String getSaltzaileIzena() { return saltzaileIzena; }
}
