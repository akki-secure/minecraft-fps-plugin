# minecraft-fps-plugin

Minecraft Java版で遊ぶ、FPS風ゲームのプラグインです。開発の途中です。

## 今できること

- 黒いライフル「ヴォルト」と弾倉を受け取る
- 射撃(毎秒5発、1発20ダメージ、射程50ブロック、弾倉30発)
- リロード(2秒、青い進み具合のバーを表示)
- 画面下の残弾表示、射撃音・弾切れ音・リロード音(音は仮のもの)
- 確認用の的(体力100の動かないゾンビ)を出す

## まだできないこと

狙う(視界の拡大)、HPバー、専用の音、宝箱、リソースパックの自動配布。

全体の目標と完成の条件は [要件定義書](docs/requirements.md) にあります。

## 必要なもの

- Minecraft Java版 26.1.2
- Java 25
- Spigot 26.1.2 のサーバー([BuildTools](https://www.spigotmc.org/wiki/buildtools/) で作ります)

## 使い方

1. プラグインとリソースパックを作ります。

   ```
   ./gradlew build resourcePack
   ```

2. `build/libs/fps-game-1.0-SNAPSHOT.jar` を、サーバーの `plugins` フォルダに入れます。
3. `build/distributions/volt-resourcepack.zip` を、Minecraft の `resourcepacks` フォルダに入れて有効にします。
4. サーバーを起動して接続します。

## コマンド

管理者(OP)だけが使えます。

| コマンド | 内容 |
|---|---|
| `/volt` | ヴォルト1丁と弾倉3個を受け取る |
| `/volt target` | 確認用のゾンビを正面に出す |

## 操作

ヴォルトを手に持ち、右クリック(Macのトラックパッドでは2本指クリック)を押し続けると撃てます。ヴォルトを持っている間は、ブロックを壊せず、叩いてもダメージを与えません。

F を押すとリロードします。弾倉が1個必要です。持ち替えると中止になります。

## 構成

| 場所 | 役割 |
|---|---|
| `src/main/java` | プラグインのプログラム |
| `src/main/resources/plugin.yml` | コマンドと権限の定義 |
| `src/test/java` | 自動テスト |
| `resourcepack` | 銃と弾倉の見た目 |
| `docs` | 要件定義書 |

## 画面遷移図・モック・ER図・API仕様書

未作成です。今は Web 画面とデータベースがないため、Web 画面を作る段階で追加します。

## ライセンス

MIT ライセンスに Commons Clause を足したものです。使用、改造、無料の配布はできますが、**販売はできません**。詳しくは [LICENSE](LICENSE)([日本語訳](LICENSE.ja.md))を見てください。
