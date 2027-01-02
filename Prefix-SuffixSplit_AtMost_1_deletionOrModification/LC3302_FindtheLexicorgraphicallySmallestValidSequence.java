                                               **Problem Statement**
You are given two strings word1 and word2.

A string x is called almost equal to y if you can change at most one character in x to make it identical to y.

A sequence of indices seq is called valid if:

The indices are sorted in ascending order.
Concatenating the characters at these indices in word1 in the same order results in a string that is almost equal to word2.
Return an array of size word2.length representing the lexicographically smallest valid sequence of indices. If no such sequence of indices exists, return an empty array.

Note that the answer must represent the lexicographically smallest array, not the corresponding string formed by those indices.

 

Example 1:

Input: word1 = "vbcca", word2 = "abc"

Output: [0,1,2]

Explanation:

The lexicographically smallest valid sequence of indices is [0, 1, 2]:

Change word1[0] to 'a'.
word1[1] is already 'b'.
word1[2] is already 'c'.
Example 2:

Input: word1 = "bacdc", word2 = "abc"

Output: [1,2,4]

Explanation:

The lexicographically smallest valid sequence of indices is [1, 2, 4]:

word1[1] is already 'a'.
Change word1[2] to 'b'.
word1[4] is already 'c'.
Example 3:

Input: word1 = "aaaaaa", word2 = "aaabc"

Output: []

Explanation:

There is no valid sequence of indices.

Example 4:

Input: word1 = "abc", word2 = "ab"

Output: [0,1]

 

Constraints:

1 <= word2.length < word1.length <= 3 * 105
word1 and word2 consist only of lowercase English letters.       


  # LC 3302 — Find the Lexicographically Smallest Valid Sequence

**Problem:** Do strings `word1` (length `n1`) aur `word2` (length `n2`) di hain. Humein `word1` ke **at most 1 index** ka character kisi bhi character se change karke `word2` ko subsequence banana hai. Return karo **lexicographically smallest valid sequence of indices** (agar possible na ho toh empty array `[]`).

**Pattern:** Prefix-Suffix Split — **Parent-String Suffix Count (`rightMatched[n1]`)**

---

## ❌ Kyun `left[]` / `right[]` (Target-Based Index Split) Yahan Tricky Hai?

  bcz agar mujhe kisi particular index par khade hoke ye pta chal jaye ki iske baad pura string match ho jayega to mere liye problem bahut simple ho jayegi
  to me har ek index k liye puchunga agar vo unmatched h mtlb parent ka character aur target ka character unequal h to agar mere paas parent k andar sufficient characters h
  jisse meri target match ho jayegi to me fir ye current characters ko replace kar skta hu nhi to nhi to ye kaam bas suffix processing se ho jayega left side se to me explore karta hi chal rha hu
  to iske liye left/right dono preprocessing unnecessary and complex h 

1. **`word1 = "vbcca"`, `word2 = "abc"` (Expected: `[0, 1, 2]`):**
   - Replacement (`k = 0`) ke baad agar seedha `right[p]` copy kar diya, toh kyunki `right[]` right-to-left greedy (largest possible indices) store karta hai, wo `[0, 1, 3]` de dega — jabki `[0, 1, 2]` chhota hai.
2. **`word1 = "ghhgghhhhhh"`, `word2 = "gg"` (Expected: `[0, 1]`):**
   - Agar `prevLeft + 1` par pehle se **exact match** mil raha ho (`word1[0] == 'g'`), aur humne bina check kiye use replace karke aage ka search `prevLeft + 2` se shuru kar diya, toh `word1[1]` skip ho jata hai aur answer `[0, 3]` aa jata hai.
   - **Rule:** Exact match par **replacement waste mat karo** — replacement sirf pehle aise mismatch par kharch karo jiske baad bacha hua suffix fit ho sake!

---

## ✅ Final Approach: Suffix Count on Parent String (`word1`)

### Key Idea
- **`rightMatched[i]`:** `word1[i ... n1 - 1]` wale suffix ke andar `word2` ke **last kitne characters** match ho sakte hain.
- Kyunki count **parent string (`word1`)** ke index `i` par store hai, isliye **`rightMatched[i + 1]` strictly `i` ke baad ke characters** hi gin raha hai — **crossing/overlap possible hi nahi hai.**

### Step-by-Step Logic
1. **Right-to-Left Precomputation:**
   - `word1` ko end (`n1 - 1`) se start (`0`) tak scan karke `rightMatched[i]` bharo.
   - **Crucial Fill Loop (`while (i >= 0)`):** Agar `word2` pehle hi poora match ho jaye (`j < 0`), tab bhi bache hue starting indices par `matched` copy karo!
     - *Kyun?* Agar `word1[0]` par mismatch ho aur aage poora `word2` match ho raha ho, toh lexicographically smallest banane ke liye humein `word1[0]` ko replace karke index `0` lena hai. Agar left side `0` reh gaya toh code `0` ko replace nahi karega!
2. **Left-to-Right Greedy Selection (`isReplaced` flag):**
   - **Case 1 (Exact Match):** `word1[i] == word2[j]` → seedha `ans[j] = i; j++;` (replacement bacha ke rakho).
   - **Case 2 (First Valid Mismatch):** `!isReplaced` **aur** (`i == n1 - 1 || rightMatched[i + 1] >= n2 - j - 1`):
     - `ans[j] = i; j++; isReplaced = true;`
     - *Note:* **`>=`** use karna zaroori hai, `==` nahi — agar suffix zyada characters match kar sakta hai, toh bache hue kam characters (`n2 - j - 1`) aaram se fit ho jayenge.
3. **Final Check:** Agar `j < n2`, poora `word2` nahi bana → return `new int[]{}`. Warna return `ans`.

---

## ⏱️ Complexity Analysis
- **Time Complexity:** `O(n1 + n2)`
- **Space Complexity:** `O(n1)` *(for `rightMatched[n1]` array on parent string `word1`)*

---

## 💻 Java Code

```java
class Solution {
    public int[] validSequence(String word1, String word2) {
        int n1 = word1.length();
        int n2 = word2.length();

        if (n1 < n2) {
            return new int[] {};
        }

        // rightMatched[i] = word2 ke last kitne chars word1[i .. n1-1] me match ho sakte hain
        int[] rightMatched = new int[n1];
        int i = n1 - 1;
        int j = n2 - 1;
        int matched = 0;

        while (i >= 0 && j >= 0) {
            if (word1.charAt(i) == word2.charAt(j)) {
                matched++;
                i--;
                j--;
            } else {
                i--;
            }
            // Note: i already decremented, store at current index i + 1
            rightMatched[i + 1] = matched;
        }

        // Crucial: complete filling remaining left indices if word2 finished early
        //yahan complete filling isliye jaruri h kyoki maan lo right side me matched characters to h lekin bich me index pe count 0 rah gya aur hum puchh rhe h ki right side me
        //tumhare paas characters h kya to merea array bolega ki nhi h isliye sabhi ko bta do ki right side me itane available h to jisse me kisi bhi index par puchhu ki right side me kitane available h to correct answer mile
      
        while (i >= 0) {
            rightMatched[i] = matched;
            i--;
        }

        i = 0;
        j = 0;
        boolean isReplaced = false;
        int[] ans = new int[n2];

        while (i < n1 && j < n2) {
            if (word1.charAt(i) == word2.charAt(j)) {
                ans[j] = i;
                j++;
            } else if (!isReplaced && (i == n1 - 1 || rightMatched[i + 1] >= n2 - j - 1)) {   // yahan pe greater than equal to isliye jaruri h kyoki maan lo right side me mujhe jarurat h only 2 character ki aur mere match ho rhe h jyda to vo to aur achha h kyoki jab 3 match ho rhe h to 2 to khhud hi match ho jaynge
                ans[j] = i;
                j++;
                isReplaced = true;
            }
            i++;
        }

        return (j < n2) ? new int[] {} : ans;
    }
}
