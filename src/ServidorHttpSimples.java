import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class ServidorHttpSimples {
    public static void main(String[] args) throws Exception {
        // Cria servidor HTTP escutando na porta 8080
        HttpServer servidor = HttpServer.create(new InetSocketAddress(8080), 0);

        /* INICIO DO CÓDIGO */
        servidor.createContext("/", troca -> {
            enviarArquivo(troca, "login.html", "text/html");
        });



        servidor.createContext("/styleLogin.css", troca -> {
            enviarArquivo(troca, "styleLogin.css", "text/css");
        });


        servidor.createContext("/professor", troca -> {
            enviarArquivo(troca, "professor.html", "text/html");
        });

        servidor.createContext("/sobre", troca -> {
            enviarArquivo(troca, "sobre.html", "text/html");
        });
        servidor.createContext("/styleSobre.css", troca -> {
            enviarArquivo(troca, "styleSobre.css", "text/css");
        });

        // Servir imagens da pasta /img
        servidor.createContext("/img", troca -> {
            String caminho = troca.getRequestURI().getPath().replaceFirst("/", "src/");
            File arquivo = new File(caminho);
            if (!arquivo.exists()) {
                System.out.println("Imagem não encontrada: " + arquivo.getAbsolutePath());
                troca.sendResponseHeaders(404, -1);
                return;
            }

            // Detectar o tipo da imagem
            String tipo = Files.probeContentType(arquivo.toPath());
            if (tipo == null) tipo = "application/octet-stream";

            byte[] bytes = Files.readAllBytes(arquivo.toPath());
            troca.getResponseHeaders().set("Content-Type", tipo);
            troca.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = troca.getResponseBody()) {
                os.write(bytes);
            }
        });



        servidor.createContext("/login", troca -> {
            String query = troca.getRequestURI().getQuery() ;
            String[] partes;
            partes = query.split("&");


            if (partes.length < 2) {
                System.out.println("Formato de query inválido.");
                troca.getResponseHeaders().set("Location", "/");
                troca.sendResponseHeaders(302, -1);
                return;
            }

            String usuario = partes[0].replace("usuario=","");
            String senha = partes[1].replace("senha=", "");


            if(usuario.equals("otavio") && senha.equals("123")){
                System.out.println("Acesso autorizado");
                troca.getResponseHeaders().set("Location", "/professor");
                troca.sendResponseHeaders(302, -1);



                return;

            }
            else {
                System.out.println("Acesso negado");


                troca.getResponseHeaders().set("Location", "/");
                troca.sendResponseHeaders(302, -1);
                return;
            }


        });



        /* FIM DO CÓDIGO */

        servidor.start();
        System.out.println("Servidor rodando em http://localhost:8080/");
    }


    private static void enviarArquivo(com.sun.net.httpserver.HttpExchange troca, String caminho, String tipo) throws IOException {
        File arquivo = new File("src/" + caminho);
        if (!arquivo.exists()) {
            System.out.println("Arquivo não encontrado: " + arquivo.getAbsolutePath());
        }
        byte[] bytes = Files.readAllBytes(arquivo.toPath());
        troca.getResponseHeaders().set("Content-Type", tipo + "; charset=UTF-8");
        troca.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = troca.getResponseBody()) {
            os.write(bytes);
        }
    }


    private static void enviarTexto(com.sun.net.httpserver.HttpExchange troca, String texto) throws IOException {
        byte[] bytes = texto.getBytes(StandardCharsets.UTF_8);
        troca.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        troca.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = troca.getResponseBody()) {
            os.write(bytes);
        }
    }
}
