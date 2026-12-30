# LC 2262 — Total Appeal of A String

**Problem:** Kisi string ke saare contiguous substrings ke **distinct characters** ka sum nikalna hai.

Ye problem direct GCD/LCM jaisa nahi dikhta, par **26-bit Bitmask** ke saath ye bhi **Log Trick (Subarray State Compression)** pattern pe solve hota hai—aur saath me iska ek aur **optimal `O(N)` Contribution Technique** bhi hai.

---

## Dono Approaches Ka Comparison

| Approach | File | Time | Space | Kab use karein? |
| :--- | :--- | :--- | :--- | :--- |
| **Log Trick + Bitmask** | `Solution1_LogTrickBitmask.java` | `O(26 * N)` | `O(26)` | Jab exact bitmask ya `OR` state track karni ho (pattern practice ke liye). |
| **Contribution Technique** | `Solution2_ContributionTechnique.java` | `O(N)` | `O(26)` | Best/fastest solution jab sirf **count of distinct chars** ka sum chahiye. |

---

## Approach 1: Log Trick + Bitmask (`Solution1_LogTrickBitmask.java`)
- Har substring ke distinct characters ko ek **26-bit `int` mask** se represent karte hain (`'a' -> bit 0`, `'b' -> bit 1`, ...).
- Bitwise `OR (|)` monotonic hai (bit sirf `0 -> 1` hoti hai), toh kisi bhi index `i` par at most **26 unique masks** hi ban sakte hain.
- Har step par `prevMask` ko naye character bit ke saath `OR` karke `currMask` me merge karte hain, aur `Integer.bitCount(newMask) * freq` ko `totalAppeal` me jodte hain.

**Optimization note:** `HashMap` + manual bit-counting loop (~1968 ms) ke bajaye reusable `int[26]` arrays + `Integer.bitCount()` use karne se runtime kaafi kam ho jata hai.

---

## Approach 2: Contribution Technique (`Solution2_ContributionTechnique.java`)
- Har substring ko alag-alag banane ke bajaye, har character `s[i]` se puchte hain: **"Tum kitne substrings ke appeal me `+1` jodoge?"**
- Double-counting rokne ke liye sirf `lastPos[ch]` (pichla index jahan `ch` mila tha, default `-1`) ke baad se shuru hone wale substrings ginte hain:
  - **Left choices (`L`):** `lastPos[ch] + 1` se `i` tak → `(i - lastPos[ch])`
  - **Right choices (`R`):** `i` se `n - 1` tak → `(n - i)`
  - **Formula:** `total += (long) (i - lastPos[ch]) * (n - i)`
- Phir `lastPos[ch] = i;` update kar dete hain.
