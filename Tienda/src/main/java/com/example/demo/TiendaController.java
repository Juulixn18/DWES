package com.example.demo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

@Controller
public class TiendaController {

	private RepositorioStockEnTxt repositorioStock = new RepositorioStockEnTxt();
	private Map<String, Double> precios = new HashMap<String, Double>();

	public TiendaController() {
		precios.put("Teclado mecanico", 45.0);
		precios.put("Raton gaming", 25.5);
		precios.put("Monitor 24 pulgadas", 130.0);
		precios.put("Auriculares USB", 32.0);
	}

	@GetMapping("/inicializa")
	public String inicializa() {
		repositorioStock.add("Teclado mecanico", 10);
		repositorioStock.add("Raton gaming", 8);
		repositorioStock.add("Monitor 24 pulgadas", 5);
		repositorioStock.add("Auriculares USB", 12);
		return "redirect:/";
	}

	@GetMapping("/")
	public String inicio(HttpSession session, Model model) {
		Map<String, Integer> carrito = (Map<String, Integer>) session.getAttribute("carrito");
		if (carrito == null) {
			carrito = new HashMap<String, Integer>();
			session.setAttribute("carrito", carrito);
		}

		prepararModelo(model, carrito, new ArrayList<String>());
		return "tienda";
	}

	@PostMapping("/actualizar")
	public String actualizarCarrito(@RequestParam Map<String, String> parametros, HttpSession session, Model model) {
		Map<String, Integer> carrito = (Map<String, Integer>) session.getAttribute("carrito");
		if (carrito == null) {
			carrito = new HashMap<String, Integer>();
		}

		List<String> avisos = new ArrayList<String>();

		for (String producto : repositorioStock.getAll().keySet()) {
			String valor = parametros.get("cant_" + producto);
			int cantidad = 0;

			if (valor != null && !valor.isEmpty()) {
				try {
					cantidad = Integer.parseInt(valor);
					if (cantidad < 0) {
						cantidad = 0;
					}
				} catch (NumberFormatException e) {
					cantidad = 0;
				}
			}

			int stockDisponible = repositorioStock.getOne(producto);
			if (cantidad > stockDisponible) {
				cantidad = stockDisponible;
				avisos.add("No hay suficiente stock de " + producto + ". Se ha ajustado al maximo disponible (" + stockDisponible + ").");
			}

			carrito.put(producto, cantidad);
		}

		session.setAttribute("carrito", carrito);
		prepararModelo(model, carrito, avisos);
		return "tienda";
	}

	@PostMapping("/comprar")
	public String finalizarCompra(HttpSession session, Model model) {
		Map<String, Integer> carrito = (Map<String, Integer>) session.getAttribute("carrito");
		List<String> avisos = new ArrayList<String>();

		if (carrito == null || carrito.isEmpty()) {
			avisos.add("El carrito esta vacio.");
			prepararModelo(model, new HashMap<String, Integer>(), avisos);
			return "tienda";
		}

		boolean hayProductos = false;
		boolean errorStock = false;

		for (String producto : carrito.keySet()) {
			int cantidadPedida = carrito.get(producto);
			if (cantidadPedida > 0) {
				hayProductos = true;
				int stockActual = repositorioStock.getOne(producto);
				if (cantidadPedida > stockActual) {
					errorStock = true;
					avisos.add("Sin stock suficiente para " + producto + " (pides " + cantidadPedida + " y quedan " + stockActual + ").");
				}
			}
		}

		if (!hayProductos) {
			avisos.add("No has seleccionado ningun producto.");
			prepararModelo(model, carrito, avisos);
			return "tienda";
		}

		if (errorStock) {
			prepararModelo(model, carrito, avisos);
			return "tienda";
		}

		double totalCompra = 0.0;
		Map<String, Integer> compraRealizada = new HashMap<String, Integer>();

		for (String producto : carrito.keySet()) {
			int cantidad = carrito.get(producto);
			if (cantidad > 0) {
				int stockRestante = repositorioStock.getOne(producto) - cantidad;
				repositorioStock.modify(producto, stockRestante);
				compraRealizada.put(producto, cantidad);
				totalCompra += cantidad * precios.get(producto);
			}
		}

		session.removeAttribute("carrito");

		model.addAttribute("compra", compraRealizada);
		model.addAttribute("precios", precios);
		model.addAttribute("total", totalCompra);
		return "ticket";
	}

	@GetMapping("/reponedor")
	public String vistaReponedor(Model model) {
		model.addAttribute("stock", repositorioStock.getAll());
		return "reponedor";
	}

	@PostMapping("/reponedor")
	public String guardarStock(@RequestParam Map<String, String> parametros, Model model) {
		for (String producto : repositorioStock.getAll().keySet()) {
			String valor = parametros.get("stock_" + producto);
			if (valor != null && !valor.isEmpty()) {
				try {
					int nuevoStock = Integer.parseInt(valor);
					if (nuevoStock >= 0) {
						repositorioStock.modify(producto, nuevoStock);
					}
				} catch (NumberFormatException e) {
					// Si meten un texto no valido se ignora
				}
			}
		}

		model.addAttribute("stock", repositorioStock.getAll());
		model.addAttribute("mensaje", "Stock actualizado correctamente.");
		return "reponedor";
	}

	private void prepararModelo(Model model, Map<String, Integer> carrito, List<String> avisos) {
		double total = 0.0;
		for (String producto : repositorioStock.getAll().keySet()) {
			int cant = carrito.getOrDefault(producto, 0);
			total += cant * precios.getOrDefault(producto, 0.0);
		}

		model.addAttribute("stock", repositorioStock.getAll());
		model.addAttribute("precios", precios);
		model.addAttribute("carrito", carrito);
		model.addAttribute("total", total);
		model.addAttribute("avisos", avisos);
	}
}