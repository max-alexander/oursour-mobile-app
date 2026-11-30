package cl.oursour.pedido.service;

// misma regla que en la app: gratis desde $50.000, retiro sin costo
public final class ReglasDespacho {

	public static final int COSTO_DESPACHO = 3990;
	public static final int MONTO_ENVIO_GRATIS = 50000;

	private ReglasDespacho() {
	}

	public static int calcular(int subtotal, boolean retiroEnTienda) {
		if (retiroEnTienda || subtotal >= MONTO_ENVIO_GRATIS || subtotal == 0) {
			return 0;
		}
		return COSTO_DESPACHO;
	}
}
