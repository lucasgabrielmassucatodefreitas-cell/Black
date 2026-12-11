package com.yflackk.ghoulmod.config;

import net.minecraftforge.common.ForgeConfigSpec;

/** Configurações editáveis do Ghoul Mod. */
public final class GhoulConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue CHANCE_NASCER_GHOUL;
    public static final ForgeConfigSpec.IntValue PONTOS_POR_NIVEL, STATUS_MAXIMO;
    public static final ForgeConfigSpec.DoubleValue DANO_POR_PONTO_FORCA, VIDA_POR_PONTO_DURABILIDADE,
            DEFESA_POR_PONTO_DURABILIDADE, DANO_KAGUNE_POR_PONTO;
    public static final ForgeConfigSpec.IntValue SANGUE_MAXIMO, SANGUE_CUSTO_ATIVAR, SANGUE_POR_CARNE;
    public static final ForgeConfigSpec.DoubleValue SANGUE_DRENO_POR_SEGUNDO, SANGUE_PERDIDO_POR_DANO;
    public static final ForgeConfigSpec.IntValue RC_INICIAL, RC_POR_PONTO_KAGUNE;
    public static final ForgeConfigSpec.DoubleValue SANIDADE_POR_DANO_KAGUNE_ATIVO,
            SANIDADE_POR_SEGUNDO_SEM_SANGUE, SANIDADE_RECUPERACAO_POR_SEGUNDO,
            SANIDADE_QUEDA_DURANTE_SURTO, REDUCAO_POR_PONTO_SANIDADE;
    public static final ForgeConfigSpec.IntValue KAGUNE_BLOQUEIO_POS_SURTO_SEGUNDOS,
            EFEITO_NIVEL_1, EFEITO_NIVEL_2, EFEITO_NIVEL_3;
    public static final ForgeConfigSpec.IntValue SANIDADE_MIN_ESTAGIO_1, SANIDADE_MIN_ESTAGIO_2;
    public static final ForgeConfigSpec.DoubleValue DANO_REJEICAO_POR_SEGUNDO;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.comment("Nascimento: a chance restante corresponde a humanos.").push("nascimento");
        CHANCE_NASCER_GHOUL = b.defineInRange("chanceNascerGhoul", 0.50, 0.0, 1.0);
        b.pop();
        b.comment("Atributos e progressão").push("status");
        PONTOS_POR_NIVEL = b.defineInRange("pontosPorNivel", 3, 1, 20);
        STATUS_MAXIMO = b.defineInRange("statusMaximo", 100, 10, 1000);
        DANO_POR_PONTO_FORCA = b.defineInRange("danoPorPontoForca", 0.25, 0.0, 10.0);
        VIDA_POR_PONTO_DURABILIDADE = b.defineInRange("vidaPorPontoDurabilidade", 1.0, 0.0, 20.0);
        DEFESA_POR_PONTO_DURABILIDADE = b.defineInRange("defesaPorPontoDurabilidade", 0.15, 0.0, 5.0);
        DANO_KAGUNE_POR_PONTO = b.defineInRange("danoKagunePorPonto", 0.4, 0.0, 10.0);
        b.pop();
        b.comment("Sistema biológico: sangue e RC").push("biologia");
        SANGUE_MAXIMO = b.defineInRange("sangueMaximo", 100, 10, 10000);
        SANGUE_CUSTO_ATIVAR = b.defineInRange("custoAtivarKagune", 20, 0, 10000);
        SANGUE_DRENO_POR_SEGUNDO = b.defineInRange("drenoSanguePorSegundo", 1.5, 0.0, 100.0);
        SANGUE_PERDIDO_POR_DANO = b.defineInRange("sanguePerdidoPorDano", 1.0, 0.0, 50.0);
        SANGUE_POR_CARNE = b.defineInRange("sangueRecuperadoPorCarne", 25, 0, 10000);
        RC_INICIAL = b.defineInRange("rcInicial", 100, 0, 100000);
        RC_POR_PONTO_KAGUNE = b.defineInRange("rcPorPontoKagune", 10, 0, 10000);
        b.pop();
        b.comment("Sistema psicológico: estresse/sanidade de 0 a 100. Em 100 ocorre surto.").push("psicologia");
        SANIDADE_POR_DANO_KAGUNE_ATIVO = b.defineInRange("sanidadePorDanoComKaguneAtivo", 4.0, 0.0, 100.0);
        SANIDADE_POR_SEGUNDO_SEM_SANGUE = b.defineInRange("sanidadePorSegundoSemSangue", 0.5, 0.0, 100.0);
        SANIDADE_RECUPERACAO_POR_SEGUNDO = b.defineInRange("recuperacaoSanidadePorSegundo", 0.2, 0.0, 100.0);
        SANIDADE_QUEDA_DURANTE_SURTO = b.defineInRange("quedaSanidadeDuranteSurto", 2.0, 0.1, 100.0);
        REDUCAO_POR_PONTO_SANIDADE = b.defineInRange("reducaoPorPontoSanidade", 0.02, 0.0, 1.0);
        KAGUNE_BLOQUEIO_POS_SURTO_SEGUNDOS = b.defineInRange("bloqueioKaguneAposSurtoSegundos", 300, 0, 72000);
        EFEITO_NIVEL_1 = b.defineInRange("efeitoNivel1", 30, 0, 100);
        EFEITO_NIVEL_2 = b.defineInRange("efeitoNivel2", 60, 0, 100);
        EFEITO_NIVEL_3 = b.defineInRange("efeitoNivel3", 85, 0, 100);
        b.pop();
        b.comment("Limites de adaptação do Kagune; Kakuja não faz parte desta versão.").push("kagune");
        SANIDADE_MIN_ESTAGIO_1 = b.defineInRange("sanidadeMinimaEstagio1", 10, 0, 100);
        SANIDADE_MIN_ESTAGIO_2 = b.defineInRange("sanidadeMinimaEstagio2", 25, 0, 100);
        DANO_REJEICAO_POR_SEGUNDO = b.defineInRange("danoRejeicaoPorSegundo", 1.0, 0.0, 100.0);
        b.pop();
        SPEC = b.build();
    }
    private GhoulConfig() {}
}
