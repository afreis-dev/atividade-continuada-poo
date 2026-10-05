package br.edu.cs.poo.ac.seguro.mediators;

public final class ValidadorCpfCnpj {
    private ValidadorCpfCnpj() {
    }

    public static boolean ehCpfValido(String cpf) {
        if (cpf == null || !StringUtils.temSomenteNumeros(cpf) || cpf.length() != 11
                || todosDigitosIguais(cpf)) {
            return false;
        }
        int primeiroDigito = calcularDigito(cpf.substring(0, 9), new int[] { 10, 9, 8, 7, 6, 5, 4, 3, 2 });
        if (primeiroDigito != cpf.charAt(9) - '0') {
            return false;
        }
        int segundoDigito = calcularDigito(cpf.substring(0, 10), new int[] { 11, 10, 9, 8, 7, 6, 5, 4, 3, 2 });
        return segundoDigito == cpf.charAt(10) - '0';
    }

    public static boolean ehCnpjValido(String cnpj) {
        if (cnpj == null || !StringUtils.temSomenteNumeros(cnpj) || cnpj.length() != 14
                || todosDigitosIguais(cnpj)) {
            return false;
        }
        int primeiroDigito = calcularDigito(cnpj.substring(0, 12),
                new int[] { 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2 });
        if (primeiroDigito != cnpj.charAt(12) - '0') {
            return false;
        }
        int segundoDigito = calcularDigito(cnpj.substring(0, 13),
                new int[] { 6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2 });
        return segundoDigito == cnpj.charAt(13) - '0';
    }

    private static int calcularDigito(String base, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < base.length(); i++) {
            soma += (base.charAt(i) - '0') * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    private static boolean todosDigitosIguais(String valor) {
        for (int i = 1; i < valor.length(); i++) {
            if (valor.charAt(i) != valor.charAt(0)) {
                return false;
            }
        }
        return true;
    }
}
