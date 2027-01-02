//                                **Problem Statement**
// You are given two strings s and t consisting of lowercase English letters.

// You may choose at most one index in s and replace the character at that index with any lowercase English letter.

// Return true if it is possible to make s a subsequence of t; otherwise, return false.

 

// Example 1:

// Input: s = "cat", t = "chat"

// Output: true

// Explanation:

// Replace s[1] from 'a' to 'h'. The resulting string is "cht".
// "cht" is a subsequence of "chat" because we can match 'c', 'h', and 't' in order.
// Example 2:

// Input: s = "plane", t = "apple"

// Output: false

// Explanation:

// The characters 'p', 'l', and 'e' can be matched in t, but the remaining characters cannot be matched while preserving the required order.
// Even after replacing any one character in s, it is impossible to make s a subsequence of t.
 

// Constraints:

// 1 <= s.length, t.length <= 105
// s and t consist only of lowercase English letters.

class Solution {
    public boolean canMakeSubsequence(String s, String t) {
        int n1 = s.length();
        int n2 = t.length();

        if (n2 < n1) {
            return false;
        }

        int[] left = new int[n1];
        int[] right = new int[n1];

        Arrays.fill(left, n2);
        Arrays.fill(right, -1);

        int i = 0;
        int j = 0;

        while (i < n1 && j < n2) {
            if (s.charAt(i) == t.charAt(j)) {
                left[i] = j;
                i++;
                j++;
            } else {
                j++;
            }
        }
        if (left[n1 - 1] < n2) {
            return true;
        }
        i = n1 - 1;
        j = n2 - 1;

        while (i >= 0 && j >= 0) {
            if (s.charAt(i) == t.charAt(j)) {
                right[i] = j;
                i--;
                j--;
            } else {
                j--;
            }
        }

        for (int k = 0; k < n1; k++) {
            int prevLeft = (k == 0) ? -1 : left[k - 1];
            int nextRight = (k == n1 - 1) ? n2 : right[k + 1];

            // Beech mein kam se kam 1 empty index hona chahiye t mein
            if (prevLeft + 1 < nextRight) {
                return true;
            }
        }

        return false;
    }


  # LC 3983 — Make String a Subsequence (At Most 1 Replacement)

**Problem:** Do lowercase strings `s` (length `n1`) aur `t` (length `n2`) di hain. Humein `s` me **at most 1 index** ke character ko kisi bhi lowercase letter se replace karne ki permission hai. Return `true` agar `s`, `t` ka subsequence ban sakta hai, warna `false`.

**Pattern:** Prefix-Suffix Split — **Type B (Position / Index Merge)**

---

## ❌ Why Earlier Approaches Failed

### 1. Simple Linear Two-Pointer Matching (LC 2486 Style)
- **Idea:** `s` aur `t` par left-to-right greedy two-pointer chalao aur dekho kitne characters match hue.
- **Kyun Fail Hua:** LC 2486 me humein bas *end me append* karna tha, isliye strictly left-to-right match chal jata hai. Yahan hum **`s` ke beech me kisi bhi ek character `s[i]` ko replace** kar sakte hain.
- **Trap:** Agar koi mismatch `s[i]` beech me aa jaye, toh linear pointer wahan ruk jata hai ya galat `t[j]` par match kar deta hai — ise ye pata nahi hota ki `s[i]` ko replace karke `s[i+1..]` ko `t` ke suffix me fit kiya ja sakta hai ya nahi.

---

### 2. Frequency / Count-Based `left[]` & `right[]` Arrays
- **Idea:** `left[i] = 1` (agar match hua) aur `right[i] = 1` rakh kar prefix/suffix sum se check karo:
  `left[k] + right[k] == n1` ya `left[k] + right[k] - 1 == n1`.
- **Kyun Fail Hua (Crossing / Overlap Problem):**
  - `left` loop aur `right` loop dono **independently** `t` par chalte hain — left ko nahi pata right ne kaun se indices use kar liye, aur right ko nahi pata left ne kaun se use kar liye.
  - Dono apne-apne loop me strictly ordered hote hain, par **merge** karte waqt order toot sakta hai.
- **Counter-Example:** `s = "abc"`, `t = "bca"` *(Expected: `false`)*
  - **Left-to-right (`left`):** `s[0] = 'a'` match hua **`t[2]`** par → `left[0] = 1`
  - **Right-to-left (`right`):** `s[2] = 'c'` match hua **`t[1]`** par, `s[1] = 'b'` match hua **`t[0]`** par → `right[1] = 2`
  - **Count check:** `left[0] + right[1] = 1 + 2 = 3 == n1` (yahan lagega sab set hai!)
  - **Asliyat:** Left wala `'a'` (`t[2]`) right wale `'b', 'c'` (`t[0], t[1]`) ke **aage (cross)** nikal chuka hai. Replaced character ke liye beech me koi jagah nahi bachi.
- **Crucial Lesson:** Subsequence matching me sirf *"Kitne match hue?"* (count) kaafi nahi hai — humein *"Kahan match hue?"* (**index `j` in `t`**) store karna padta hai.

---

### 3. `Integer.MAX_VALUE` Overflow Bug in Index-Based Approach
- **Mistake:** `Arrays.fill(left, Integer.MAX_VALUE);` karke split condition likh di:
  ```java
  if (prevLeft + 1 < nextRight) ..... IntMax+1 overflow kar jayega is vajah se hum default max n2 le skte h 

  ---

## ✅ Working Intuition (Index-Based Prefix-Suffix Split)

1. **`left[i]` (Greedy Prefix Match):**
   - `s[0..i]` ko `t` me left-to-right greedily match karo.
   - `left[i]` = **smallest index in `t`** jahan `s[i]` match hua (unmatched = `n2`).
   - *Goal:* Jitna jaldi match hoga, aage ke characters ke liye `t` me utni zyada jagah bachegi.

2. **`right[i]` (Greedy Suffix Match):**
   - `s[i..n1-1]` ko `t` me right-to-left greedily match karo.
   - `right[i]` = **largest index in `t`** jahan `s[i]` match hua (unmatched = `-1`).
   - *Goal:* Jitna late (right side) match hoga, pehle ke characters ke liye `t` me utni zyada jagah bachegi.

3. **Case 0 — No Replacement Needed:**
   - Agar `left[n1 - 1] < n2`, toh poora `s` pehle se hi `t` ka subsequence hai → `return true;`

4. **Case 1 — Replace `s[k]`:**
   - Har index `k` (`0` to `n1 - 1`) ko split point maan kar check karo:
     - `prevLeft = (k == 0) ? -1 : left[k - 1]`
     - `nextRight = (k == n1 - 1) ? n2 : right[k + 1]`
   - Check condition:
     ```java
     if (prevLeft + 1 < nextRight) {
         return true;
     }
     ```
   - Iska matlab `prevLeft` aur `nextRight` ke beech `t` me **kam se kam 1 empty index** bacha hai jisme hum apna replaced `s[k]` fit kar sakte hain.

---

## 💻 Dry Run

**Example 1:** `s = "cat"`, `t = "chat"` (`n1 = 3`, `n2 = 4`)
- `left` = `[0, 2, 3]` (`'c'` at 0, `'a'` at 2, `'t'` at 3)
- `right` = `[0, 2, 3]`
- At `k = 1` (`'a'` ko replace karein):
  - `prevLeft = left[0] = 0`
  - `nextRight = right[2] = 3`
  - `0 + 1 < 3` → **`1 < 3` (`true`)**

**Example 2:** `s = "plane"`, `t = "apple"` (`n1 = 5`, `n2 = 5`)
- `left` = `[1, 3, 5, 5, 5]` (`'p'` at 1, `'l'` at 3, baaki unmatched = `5`)
- `right` = `[-1, -1, 0, -1, 4]` (`'e'` at 4, `'a'` at 0)
- Kisi bhi `k` ke liye `prevLeft + 1 < nextRight` satisfy nahi hota → **`false`**

---

## ⏱️ Complexity Analysis

- **Time Complexity:** `O(n1 + n2)` *(since pointer `j` scans `t` left-to-right and right-to-left)*
- **Space Complexity:** `O(n1)` *(for `left[n1]` and `right[n1]` arrays)*

---


    ## ✅ Solution 2: Suffix Count on Parent String (`t`)

### 💡 Why Count on Parent (`t`) Works (When Count on `s` Failed)?
Subsequence ki ordering sirf **Parent string (`t`) ke index `j`** se lock hoti hai, Target string (`s`) ke index se nahi:

- **Target (`s`) par count (`left[i]`, `right[i]`):** ❌ **FAIL** — kyunki `left` aur `right` dono `t` par independently chalte hain. Merge karte waqt `t` ki boundary gayab hoti hai, isliye crossing/overlap ho sakta hai (e.g., `s = "abc"`, `t = "bca"`).
- **Parent (`t`) par suffix count (`right[j]`):** ✅ **PASS** — kyunki `right[j + 1]` ka matlab hai *"`t[j + 1 ... n2 - 1]` ke andar `s` ke last kitne characters fit ho sakte hain."*
  - Yahan index **`j` ek fixed boundary** ban jata hai.
  - Replaced character **`t[j]`** par baithta hai (`<= j`), aur bache hue saare characters strictly **`t[j + 1 ... n2 - 1]`** ke andar match hote hain (`>= j + 1`).
  - Crossing/overlap mathematically impossible hai!
 
**Note->Basically jab hum parent string k upar count kar rhe h to hum ye puchh rhe h parent string se ki bhai agar hum current characters ko replace karde to kya tumhare paas
 itane sufficient characters h ki meri bachi hui string(s) tumhare bache hue string(t) se match ho jayegi.
 
### Key Implementation Details (No Bugs)
1. **Complete `while (j >= 0)` Fill Loop:** Agar `s` (`i`) pehle hi poora match ho jaye (`i < 0`), tab bhi bache hue left indices par `matched` copy karo — taaki left side wale `right[j]` `0` na reh jayein. *(Ye bug-free practice hai, aur **LC 3302** jaise lexicographically smallest problems me strictly required hoti hai.)*
2. **Use `>=` instead of `==`:** `right[j + 1] >= n1 - i - 1` hamesha safe condition hai (agar suffix zyada characters match kar sakta hai toh kam characters toh easily fit ho hi jayenge).

### ⏱️ Complexity Analysis
- **Time Complexity:** `O(n1 + n2)`
- **Space Complexity:** `O(n2)` *(for `right[n2]` array on parent string `t`)*

### 💻 Java Code

```java
class Solution {
    public boolean canMakeSubsequence(String s, String t) {
        int n1 = s.length();
        int n2 = t.length();

        if (n2 < n1) {
            return false;
        }

        // right[j] = s ke last kitne characters t[j .. n2-1] me match ho sakte hain
        int[] right = new int[n2];
        int i = n1 - 1;
        int j = n2 - 1;
        int matched = 0;

        // Complete fill loop: even if i < 0, keep filling matched for remaining j
        while (j >= 0) {
            if (i >= 0 && s.charAt(i) == t.charAt(j)) {
                matched++;
                i--;
            }
            right[j] = matched;
            j--;
        }

        i = 0;
        j = 0;
        boolean replaced = false;

        while (i < n1 && j < n2) {
            if (s.charAt(i) == t.charAt(j)) {
                i++;
            } else if (!replaced && (j == n2 - 1 || right[j + 1] >= n1 - i - 1)) {
                // Boundary locked at j: remaining suffix strictly fits in t[j+1 .. n2-1]
                replaced = true;
                i++;
            }
            j++;
        }

        return i == n1;
    }
}
