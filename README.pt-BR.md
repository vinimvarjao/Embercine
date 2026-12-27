# Embercine: fork não oficial do NuvioTV com visual escuro e quente para Android TV e Fire TV

**O Embercine é um app de mídia gratuito e de código aberto para Android TV e Amazon Fire TV,
criado a partir do [NuvioTV](https://github.com/NuvioMedia/NuvioTV) e redesenhado com o visual do
[Emberpick](https://github.com/vinimvarjao/emberpick): fundo escuro e quente, e uma linha de luz
âmbar no que está em foco.** Não é feito, aprovado nem mantido pela equipe do Nuvio.
[English](README.md) · Português (Brasil)

<img src="https://github.com/vinimvarjao/Embercine/releases/download/v1.2.0-beta.10-emberpick.1/barra-lateral.jpg" width="800" alt="Embercine na TV, com a barra lateral de vidro aberta e a luz âmbar no item em foco">

## Em resumo

| | |
|---|---|
| **O que é** | Um fork visual do NuvioTV 1.2.0-beta.10. As fontes são suas (addons do Stremio) |
| **Preço / licença** | Gratuito, [GPL-3.0](LICENSE) |
| **Onde funciona** | Android TV e Fire TV (APKs de 32 e 64 bits) |
| **Instalar** | Baixe da [última versão](https://github.com/vinimvarjao/Embercine/releases/latest) |
| **Conteúdo** | Nenhum incluído |

## O que muda em relação ao NuvioTV?

- **Tema Ember como padrão**: fundo quente, sem caixas em repouso, e uma linha de luz no lugar
  do contorno. Os outros temas mudam só a cor de destaque.
- **Barra lateral, diálogos e painéis do player em vidro.**
- **Fonte do sistema como padrão.**

## Instalar

| Aparelho | Arquivo |
|---|---|
| Fire TV Stick e a maioria das TVs de 32 bits | `Embercine-emberpick-2-armeabi-v7a.apk` |
| Android TV de 64 bits | `Embercine-emberpick-2-arm64-v8a.apk` |

O Embercine instala como um app próprio (`app.embercine.tv`), ao lado do oficial. Se você usava a
versão anterior (**Nuvio Debug**), adicione os addons de novo no Embercine e depois desinstale a antiga.

Os APKs publicados são assinados com este certificado (SHA-256):
`84d073317acba8b322fefd0174aab8a083e2aaff782ae23f09d1efbef8815348`

## Limitações

- **Sem login da conta Nuvio:** o build não tem as chaves de servidor (Supabase, TMDB, Trakt).
  Addons do Stremio podem ser adicionados normalmente.
- Algumas telas ainda citam o Nuvio quando falam dos serviços dele (conta, sync, apoio).

Não leve problemas do Embercine para a equipe do Nuvio.

## Código e compilação

As mudanças estão na branch
[`visual-emberpick`](https://github.com/vinimvarjao/Embercine/tree/visual-emberpick); a maior
parte do visual fica em `app/src/main/java/com/nuvio/tv/ui/theme/Light.kt`.

```bash
git clone -b visual-emberpick https://github.com/vinimvarjao/Embercine.git
cd Embercine
./gradlew :app:assembleFullDebug
```

O APK publicado foi compilado com compileSdk 35 e com o
[motor Usenet do Nuvio](https://github.com/NuvioMedia/nuvio-usenet-engine) pré-compilado, em vez
de compilá-lo do zero.

## Créditos e licença

Quase todo o app é trabalho dos autores do [NuvioTV](https://github.com/NuvioMedia/NuvioTV). Se
você quer o app oficial, ou apoiar o desenvolvimento dele, vá em [nuvio.tv](https://nuvio.tv).
Distribuído sob a [GNU GPL v3.0](LICENSE).
