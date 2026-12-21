package com.kuronami.compasstomapxaeros.event;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * 1 player ぶんの観測状態。**Minecraft のクラスに一切触れない**（JUnit から直接テストするため）。
 *
 * <p>サーバ tick は単一スレッドだが、ログイン / ログアウトの event は別経路から来るので
 * synchronized で守る。
 */
final class PlayerState {

    /** 登録済み key の保持上限（player ごと）。 */
    static final int MAX_SEEN = 512;

    /**
     * ログイン直後に「登録しない」窓の長さ (tick)。1.5 秒。
     *
     * <p>コンパスは検索結果を持ち越すので、ログイン時点で FOUND なのは<b>前のセッションの結果</b>で
     * あって新しい発見ではない。そのまま登録すると、別の次元でログインした時にそこへ他次元の
     * 座標が立つ。この窓の間に実際の検索が完了することはない (GUI を開いて対象を選ぶ操作が要る)。
     */
    static final int PRIMING_TICKS = 30;

    /** 既に登録した key。LRU で {@link #MAX_SEEN} 件まで保持。 */
    private final Set<String> seen = new LinkedHashSet<>();

    /**
     * ログイン時点で既に FOUND だった発見の key → その時の座標集合。
     * **登録しないが {@link #seen} には入れない。**
     *
     * <p>seen に入れてしまうと、そのセッション中ずっとその対象を登録できなくなる。
     * 実害: 利用者がピンを削除して入り直し、同じ対象を再検索しても<b>何も起きない</b>。
     *
     * <p><b>解除は「座標が動いたこと」で判定する。「FOUND が手元から消えたこと」では判定しない。</b>
     * 理由は2つあり、どちらも実装を間違えるとこの窓が牙を剥く:
     *
     * <ul>
     *   <li><b>SEARCHING を観測できるとは限らない。</b> Nature's Compass の探索は
     *       {@code WorldWorkerManager} に載り、サーバ tick の先頭 ({@code ServerTickEvent.Pre}) で
     *       進む。検索要求の処理は tick の末尾なので、近くのバイオームなら
     *       <b>次の player tick が回る前に FOUND へ戻る</b>。「再検索は必ず SEARCHING を通るから
     *       そこで解除できる」という前提は成り立たず、それに頼ると<b>再検索しても永久に
     *       登録されない</b>（ログイン時に出ていたバイオームを、近くで引き直した時）。</li>
     *   <li><b>手元に無いことは「検索し直した」ことを意味しない。</b> チェストに預ける・死亡で落とす・
     *       額縁に飾るだけで FOUND は観測されなくなる。それで解除すると、取り出しただけの
     *       持ち越し結果が「新しい発見」として登録される（別の次元で取り出すと、そこへ
     *       他次元の座標が立つ＝この窓が防ぐはずだったもの）。</li>
     * </ul>
     *
     * <p>座標で見ればどちらも起きない。Nature's Compass の格子はプレイヤーの現在地に固定されるので、
     * <b>少しでも動いてから検索し直せば座標は変わる</b>。逆に座標が1ブロックも変わらないなら、
     * 立つはずのピンは既にあるものと同じ位置なので、抑制したままで実害が無い。
     */
    private final Map<String, Set<Long>> staleAtLogin = new HashMap<>();

    private int primingTicksLeft = PRIMING_TICKS;

    private static final String UNVERIFIED_OWNER = "<unverified>";

    /**
     * Structure Compass の保存位置 (dim|x|z) → クールダウン中に最初に見た構造物 ID、
     * またはクールダウン外／priming 中に観測した未検証位置を示す {@link #UNVERIFIED_OWNER}。
     * 対象を変えると target は変わるが古い found 情報が残るため、同じ位置で別 ID が現れたら
     * 登録しない（§6.3）。SC の保存 Y は常に 0 のため key に含めない。上限は {@link #MAX_SEEN} 件。
     */
    private final Map<String, String> infoOwner = new java.util.LinkedHashMap<>();

    /** クールダウン無しで無視した位置の debug ログを 1 回に間引くための集合（上限 {@link #MAX_SEEN}）。 */
    private final Set<String> loggedNoCooldown = new LinkedHashSet<>();

    /**
     * Structure Compass の found 情報がこの位置で初めて見た ID と一致するか。
     * 不一致なら古い found 情報の巻き添えなので登録してはいけない。
     */
    synchronized boolean acceptStructureCompass(String posDimKey, String structureId) {
        String owner = infoOwner.get(posDimKey);
        if (owner == null) {
            infoOwner.put(posDimKey, structureId);
            if (infoOwner.size() > MAX_SEEN) {
                Iterator<String> it = infoOwner.keySet().iterator();
                it.next();
                it.remove();
            }
            return true;
        }
        return owner.equals(structureId);
    }

    /**
     * Structure Compass の発見を今すぐ登録してよいかを一括判定する純関数。
     * Structure Compass は検索実行時（成功・失敗共通）にアイテムクールダウン（100 tick）を付与し、
     * 失敗時は {@code STRUCTURE_INFO} を消去する。{@code priming || !onCooldown} の位置は
     * {@link #UNVERIFIED_OWNER} として記録し、2本目検索による共有クールダウン経由の偽ピンを防ぎ、
     * 次元不一致時は {@code seen} を消費せずに弾く。
     */
    synchronized boolean shouldRegisterStructureCompass(
            String dimensionId, String structureId, int x, int z,
            boolean priming, boolean onCooldown, boolean dimMatches) {
        if (priming || !onCooldown) {
            markUnverifiedStructureInfo(dimensionId + "|" + x + "|" + z);
            return false;
        }
        if (!acceptStructureCompass(dimensionId + "|" + x + "|" + z, structureId)) return false;
        if (!dimMatches) return false;
        return shouldRegister(DedupeKeys.structureCompass(dimensionId, structureId, x, z), x, z, false);
    }

    private void markUnverifiedStructureInfo(String posDimKey) {
        if (!infoOwner.containsKey(posDimKey)) {
            infoOwner.put(posDimKey, UNVERIFIED_OWNER);
            if (infoOwner.size() > MAX_SEEN) {
                Iterator<String> it = infoOwner.keySet().iterator();
                it.next();
                it.remove();
            }
        }
    }

    /** クールダウン無し時の debug ログを同一位置につき 1 回だけ出すための判定。 */
    synchronized boolean shouldLogNoCooldown(String dimensionId, int x, int z) {
        String posKey = dimensionId + "|" + x + "|" + z;
        if (!loggedNoCooldown.add(posKey)) return false;
        if (loggedNoCooldown.size() > MAX_SEEN) {
            Iterator<String> it = loggedNoCooldown.iterator();
            it.next();
            it.remove();
        }
        return true;
    }

    /** チャンク未ロード時の安全な Y 推定フォールバック（純関数）。 */
    static int fallbackY(String dimensionId, String resourceId, boolean isBiome) {
        if ("minecraft:the_end".equals(dimensionId)) return 64;
        if ("minecraft:the_nether".equals(dimensionId)) return 96;
        if (isBiome) return 96;
        String lower = resourceId == null ? "" : resourceId.toLowerCase();
        if (lower.contains("mineshaft") || lower.contains("dungeon")
                || lower.contains("stronghold") || lower.contains("ancient_city")
                || lower.contains("trial_chambers")) return 40;
        if (lower.contains("ocean_monument") || lower.contains("shipwreck")
                || lower.contains("buried_treasure")) return 80;
        return 96;
    }

    /** @return この走査が priming 窓の中か。窓は走査1回につき1 tick ぶん消費する。 */
    synchronized boolean consumePrimingTick() {
        if (primingTicksLeft <= 0) return false;
        primingTicksLeft--;
        return true;
    }

    /**
     * この発見を今すぐ登録してよいか。登録すると決めた時だけ {@link #seen} に記録する。
     *
     * @param key     {@link DedupeKeys} が作った判定 key
     * @param x       コンパスが返した X（持ち越し判定に使う。key には入っていないことがある）
     * @param z       コンパスが返した Z
     * @param priming この走査が priming 窓の中か
     */
    synchronized boolean shouldRegister(String key, int x, int z, boolean priming) {
        long pos = packPos(x, z);
        if (priming) {
            staleAtLogin.computeIfAbsent(key, ignored -> new LinkedHashSet<>()).add(pos);
            return false;
        }
        Set<Long> stalePositions = staleAtLogin.get(key);
        if (stalePositions != null) {
            // どれかの持ち越し座標と同じなら、並び替えた古いコンパスも抑制する。
            if (stalePositions.contains(pos)) return false;
            // 座標が動いた＝検索し直した。以後は普通の発見として扱う。
            staleAtLogin.remove(key);
        }
        if (!seen.add(key)) return false;
        if (seen.size() > MAX_SEEN) {
            Iterator<String> it = seen.iterator();
            it.next();
            it.remove();
        }
        return true;
    }

    private static long packPos(int x, int z) {
        return ((long) x << 32) | (z & 0xffffffffL);
    }
}
