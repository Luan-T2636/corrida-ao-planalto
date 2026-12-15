package abc;


/** Catalogue of the costumes in the supplied reference sheets. */
final class Outfits {
    static final int COUNT=6;
    static final int[] COUNTS={5,6,5,5,5,6,6,6,6,6};
    static final String[][] NAMES={
        {"Presidencial","Faz o L","Praia","Metalúrgico","Listrado retrô"},
        {"Original","Casual","Paletó de gala","Praia Brasil","Capitão","Listrado"},
        {"Escritor","Palestrante","Praia geométrica","Psiquiatra","Ideias em ação"},
        {"Formal","Casual","Praia urbana","Roqueiro","Mobilização"},
        {"Toga","Formal","Casual","Praia","Juiz da arena"},
        {"Presidencial","Golfe","Casual americano","Praia listrada","Gala dourada","Retrô executivo"},
        {"Presidencial","Casual","Ciclismo","Praia coral","Inverno","Gala"},
        {"Parlamentar","Polo","Esportivo Brasil","Praia náutica","Gala com colete","Urbano retrô"},
        {"Presidencial","Casual russo","Agente retrô","Militar russo","Judô","Praia"},
        {"Formal","Zhongshan","Tang festivo","Casual","Verão","Cerimônia"}
    };
    static final String[][] DETAILS={
        {"Terno escuro, colete e gravata.","Camiseta vermelha e tênis.","Camisa leve e bermuda floral.","Macacão azul e ferramenta.","Listras retrô e suspensórios."},
        {"Terno clássico e gravata verde.","Polo azul e bermuda cáqui.","Elegância (de cerimônia) para o Planalto.","Camisa leve, shorts do Brasil e chinelo.","Farda militar em clima de missão.","Fantasia de desenho animado."},
        {"Paletó, malha verde e livro.","Cardigã e expressão de palestra.","Camisa verde e bermuda geométrica.","Jaleco, camisa e gravata.","Colete amarelo e bolsa de ideias."},
        {"Jaqueta verde e camisa escura.","Moletom amarelo e preto.","Regata e bermuda xadrez.","Couro, correntes e botas.","Jaqueta amarela e bolsa transversal."},
        {"Toga preta e gravata roxa.","Terno escuro e gravata roxa.","Polo verde e calça cáqui.","Camisa estampada, toalha e chinelo.","Capa e balança de fantasia."},
        {"Terno azul e gravata vermelha.","Boné vermelho, polo e taco.","Jaqueta azul e jeans.","Camisa aberta e bermuda listrada.","Paletó dourado e borboleta.","Terno risca de giz e maleta."},
        {"Conjunto vermelho clássico.","Blusa vinho e jeans.","Capacete e uniforme roxo.","Camisa coral e bermuda clara.","Casaco bege e cachecol.","Vestido verde e xale vermelho."},
        {"Terno escuro e gravata azul.","Polo azul e calça cáqui.","Agasalho azul com Brasil.","Camisa branca e bermuda náutica.","Colete claro e borboleta.","Jaqueta verde, camiseta e jeans."},
        {"Terno escuro e gravata vinho.","Agasalho azul e vermelho.","Sobretudo e maleta.","Farda verde de fantasia.","Quimono branco e faixa preta.","Chapéu, camisa azul e bermuda."},
        {"Terno escuro e gravata vermelha.","Conjunto cinza de gola fechada.","Traje vermelho com bordados.","Jaqueta bege e camisa azul.","Camisa branca e ondas azuis.","Traje verde com detalhes dourados."}
    };
    static int count(int who){return COUNTS[who];}
    static boolean valid(int who,int item){return who>=0&&who<COUNTS.length&&item>=0&&item<count(who);}
    static int price(int who,int item){return who==1?new int[]{0,80,180,180,120,120}[item]:new int[]{0,80,120,180,120,180}[item];}
    static String name(int who,int item){return NAMES[who][item];}
    static String description(int who,int item){return DETAILS[who][item];}
}
