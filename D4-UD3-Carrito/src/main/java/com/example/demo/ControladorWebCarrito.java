package com.example.demo;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

@Controller
public class ControladorWebCarrito {
	
	private static final Map<String, Integer>PELIS_Y_PRECIOS= 
		Map.of("Matrix",4,
				"Benny and June",3,
				"Fast and furious",10,
				"Mad max",4);
	
	
	RepositorioStockEnTxt repoStock;
	
	public ControladorWebCarrito() {
		repoStock=new RepositorioStockEnTxt();
		if(repoStock.getAll().isEmpty()) {
			for (Map.Entry<String, Integer> par:PELIS_Y_PRECIOS.entrySet()) {
				repoStock.add(par.getKey(), 10);
			}
			repoStock.save();
		}
	}
	
	@GetMapping
	public String tienda(Model modelo, HttpSession sesion) {
		Map<String, Integer>carrito=(Map<String,Integer>)sesion.getAttribute("carrito");
		if(carrito==null) {
			carrito=new HashMap<String,Integer>();
		}
		
		
		modelo.addAttribute("carrito",carrito);
		modelo.addAttribute("productos",PELIS_Y_PRECIOS.keySet());
		
		return "tienda";
	}
	
	
	@PostMapping
	public String procesarCarrito(Model modelo, @RequestParam Map<String, String> parámetros,
			HttpSession sesion ) {
		
		Map<String, Integer>carrito=(Map<String,Integer>)sesion.getAttribute("carrito");
		if(carrito==null) {
			carrito=new HashMap<String,Integer>();
		}
		
		for(String param:parámetros.keySet()) {
			if(! param.equals("submit")) {
				carrito.put(param,Integer.parseInt(parámetros.get(param)));
			}
		}
		
		sesion.setAttribute("carrito", carrito);
		modelo.addAttribute("carrito",carrito);
		modelo.addAttribute("productos",PELIS_Y_PRECIOS.keySet());
		
		return "tienda";
	}
	
	@PostMapping("/compra")
	public String procesarCompra() {
		
		return "Lista-de-la-compra";
	}
}
