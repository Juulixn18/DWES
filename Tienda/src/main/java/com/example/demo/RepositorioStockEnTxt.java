package com.example.demo;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

public class RepositorioStockEnTxt {
	protected Map<String, Integer> stock;
	protected final static String RUTA_FICHERO = "stock.txt";

	public RepositorioStockEnTxt() {
		super();
		stock = load();
	}

	public Map<String, Integer> load() {
		Map<String, Integer> res = new HashMap<String, Integer>();
		try (
			BufferedReader entrada = new BufferedReader(new FileReader(RUTA_FICHERO))
		) {
			String linea;
			while ((linea = entrada.readLine()) != null) {
				String[] campos = linea.split(":");
				if (campos.length > 1) res.put(campos[0], Integer.parseInt(campos[1]));
				else System.err.println("Error leida linea no valida " + linea);
			}
		} catch (FileNotFoundException e) {
			System.err.println("Problema no existe archivo " + RUTA_FICHERO);
		} catch (IOException e) {
			System.err.println("Problema leyendo archivo " + RUTA_FICHERO);
		}
		return res;
	}

	public boolean save() {
		try (
			PrintWriter salida = new PrintWriter(new FileWriter(RUTA_FICHERO))
		) {
			for (Map.Entry<String, Integer> valor : stock.entrySet()) {
				salida.printf("%s:%d\n", valor.getKey(), valor.getValue());
			}
		} catch (IOException e1) {
			System.err.println("ERROR GUARDANDO STOCK");
			return false;
		}
		return true;
	}

	public Map<String, Integer> getAll() {
		return stock;
	}

	public Integer getOne(String producto) {
		return stock.get(producto);
	}

	public void add(String producto, Integer cantidad) {
		stock.put(producto, cantidad);
		save();
	}

	public void del(String producto) {
		stock.remove(producto);
		save();
	}

	public void modify(String producto, Integer cantidad) {
		stock.put(producto, cantidad);
		save();
	}
}