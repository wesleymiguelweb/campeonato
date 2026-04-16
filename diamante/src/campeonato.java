import java.util.*;

public class campeonato {


    static Map<String, int[]> estatisticasTimes = new HashMap<>();
    static int totalGolsCampeonato = 0;

    public static void main(String[] args) {
        String[] partidas = {
                "Flamengo:3:1:Palmeiras",
                "Corinthians:0:2:São Paulo",
                "Atletico-MG:2:2:Fluminense",
                "Palmeiras:1:0:Corinthians",
                "São Paulo:3:2:Flamengo",
                "Fluminense:0:1:Atletico-MG",
                "Flamengo:2:0:Corinthians",
                "Palmeiras:4:1:Fluminense",
                "São Paulo:1:0:Atletico-MG",
                "Corinthians:1:1:Fluminense",
                "Atletico-MG:0:2:Flamengo",
                "Fluminense:1:2:São Paulo"
        };

        for (String linha : partidas) {
            String[] dadosPartida = parsearPartida(linha);
            if (dadosPartida != null) {
                atualizarClassificacao(dadosPartida);
            }
        }

        exibirClassificacao();

        System.out.println("\n=== Categorias dos Times ===");
        estatisticasTimes.forEach((time, stats) -> {
            String categoria = definirCategoria(stats[0]);
            System.out.printf("%-15s -> %s%n", time, categoria);
        });

        analisesComStreams(partidas.length);
        gerarRelatorioFinal();
    }

    public static String[] parsearPartida(String linha) {
        try {
            String[] campos = linha.split(":");
            if (campos.length != 4) return null;

            String timeCasa = campos[0].trim().toUpperCase();
            int golsCasa = Integer.parseInt(campos[1].trim());
            int golsFora = Integer.parseInt(campos[2].trim());
            String timeFora = campos[3].trim().toUpperCase();
            return new String[]{timeCasa, String.valueOf(golsCasa), String.valueOf(golsFora), timeFora};
        } catch (Exception e) {
            System.out.println("[ERRO] Linha inválida: " + linha);
            return null;
        }
    }

    public static void atualizarClassificacao(String[] dados) {
        String timeCasa = dados[0];
        int golsCasa = Integer.parseInt(dados[1]);
        int golsFora = Integer.parseInt(dados[2]);
        String timeFora = dados[3];

        estatisticasTimes.putIfAbsent(timeCasa, new int[6]);
        estatisticasTimes.putIfAbsent(timeFora, new int[6]);


        estatisticasTimes.get(timeCasa)[4] += golsCasa;
        estatisticasTimes.get(timeCasa)[5] += golsFora;
        estatisticasTimes.get(timeFora)[4] += golsFora;
        estatisticasTimes.get(timeFora)[5] += golsCasa;

        totalGolsCampeonato += (golsCasa + golsFora);

        if (golsCasa > golsFora) {
            estatisticasTimes.get(timeCasa)[0] += 3;
            estatisticasTimes.get(timeCasa)[1]++;
            estatisticasTimes.get(timeFora)[3]++;
        } else if (golsCasa < golsFora) {
            estatisticasTimes.get(timeFora)[0] += 3;
            estatisticasTimes.get(timeFora)[1]++;
            estatisticasTimes.get(timeCasa)[3]++;
        } else {
            estatisticasTimes.get(timeCasa)[0]++;
            estatisticasTimes.get(timeFora)[0]++;
            estatisticasTimes.get(timeCasa)[2]++;
            estatisticasTimes.get(timeFora)[2]++;
        }
    }

    public static void exibirClassificacao() {
        System.out.println("\n=== Classificação ===");
        System.out.printf("%-15s %3s %3s %3s %3s %3s%n", "Time", "Pts", "V", "E", "D", "SG");

        List<Map.Entry<String, int[]>> listaTimes = new ArrayList<>(estatisticasTimes.entrySet());


        listaTimes.sort((a, b) -> {
            int pA = a.getValue()[0];
            int pB = b.getValue()[0];
            if (pA != pB) return pB - pA;
            int sgA = a.getValue()[4] - a.getValue()[5];
            int sgB = b.getValue()[4] - b.getValue()[5];
            return sgB - sgA;
        });

        for (Map.Entry<String, int[]> entrada : listaTimes) {
            int[] s = entrada.getValue();
            int saldo = s[4] - s[5];
            System.out.printf("%-15s %3d %3d %3d %3d %3d%n", entrada.getKey(), s[0], s[1], s[2], s[3], saldo);
        }
    }

    public static String definirCategoria(int pontos) {
        if (pontos >= 20) return "LÍDER";
        if (pontos >= 9) return "G4 — zona de classificação";
        if (pontos >= 5) return "MEIO DE TABELA";
        if (pontos >= 2) return "ALERTA";
        return "REBAIXAMENTO";
    }

    public static void analisesComStreams(int totalPartidas) {
        System.out.println("\n=== Análises com Streams ===");


        estatisticasTimes.entrySet().stream()
                .max(Comparator.comparingInt(e -> e.getValue()[4]))
                .ifPresent(e -> System.out.println("Ataque mais positivo: " + e.getKey() + " (" + e.getValue()[4] + " gols)"));


        estatisticasTimes.entrySet().stream()
                .min(Comparator.comparingInt(e -> e.getValue()[5]))
                .ifPresent(e -> System.out.println("Defesa menos vazada: " + e.getKey() + " (" + e.getValue()[5] + " sofridos)"));


        double media = (double) totalGolsCampeonato / totalPartidas;
        System.out.printf("Média de gols por partida: %.2f%n", media);
    }

    private static void gerarRelatorioFinal() {
        System.out.println("\n" + "=".repeat(35));
        System.out.println("       RELATÓRIO FINAL");
        System.out.println("=".repeat(35));

        estatisticasTimes.entrySet().stream()
                .max((a, b) -> {
                    if (a.getValue()[0] != b.getValue()[0]) return a.getValue()[0] - b.getValue()[0];
                    return (a.getValue()[4] - a.getValue()[5]) - (b.getValue()[4] - b.getValue()[5]);
                })
                .ifPresent(e -> System.out.println("GRANDE CAMPEÃO: " + e.getKey()));

        System.out.println("Total de gols no torneio: " + totalGolsCampeonato);
        System.out.println("=".repeat(35));
    }
}