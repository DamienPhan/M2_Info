n = 256421989943231900228615800733563278013
Phi = 2**128

masque = (1<<64)-1
s = 1 << 128

def toint(L):
    # prenant en argument une liste d'entiers de 64 bits et retournant l'entier représenté par cette liste
    # Cette fonction pourra être utilisée pour les tests et la vérification des résultats.
    # Elle est exemptée de la contrainte des 128 bits, puisqu'elle sert uniquement à vérifier les calculs. Utilisez les opérateurs | et << pour l'implémenter
    val = 0
    for i, c in enumerate(L):
        val |= (c & masque) << (i*64)
    return val
    
    
def tolist(a):
    # prend en argument un entier de 128 bits et retourne une liste de deux mots de 64 bits représentant cet entier. Utilisez >> et un masque avec l'opérateur &
    # tolist(2**64 + 5) == [5, 1]
    assert a < s
    return [a & masque, (a >> 64) & masque]
    
def modphi(x):
    # prenant en argument un entier de 256 bits représenté par une liste de quatre mots et retournant le reste de sa division par Phi = 2^128.
    # Le résultat sera représenté par une liste de deux mots de 64 bits.
    # x = [a,b,c,d]
    res = [0]*2
    res[0] = x[0]
    res[1] = x[1]
    return res

def divphi(x):
    # prenant en argument une liste de quatre mots représentant un entier de 256 bits et retournant le quotient de sa division entière par Phi.
    # Le résultat sera une liste de deux mots.
    # return x[2:]
    return [x[2],x[3]]


def plus(x,y):
    res = [0]*4
    ret = 0 
    for i in range(4):
       somme = x[i]+y[i]+ret
       # On verif que ca tient bien sur 128 bits
       assert somme < s
       
       res[i] = somme & masque
       ret = somme >> (1<<6)            # pareil que 64
    return res,ret


def moins(x, y):
    res = [0] * 2
    ret = 0
    for i in range(2):
        d = x[i] - y[i] - ret
        assert d < s
        
        if d < 0:
            d = d + (1<<64)
            ret = 1
        else:
            ret = 0
        res[i] = d
    return res

def multiplication(x,y):
    res = [0]*4
    for i in range(2):
        ret = 0 
        for j in range(2):
            tab = x[i] * y[j] + ret + res[i+j]
            assert tab < s
            res[i+j] = tab & masque
            ret = tab >> (1<<6)
        res[i+2]= ret
    return res

def comparer(x, y):
    # x = [x[0],x[1]]
    x_haut, x_bas = x[1], x[0]
    y_haut, y_bas = y[1], y[0]

    if x_haut > y_haut:
        return 1
    if x_haut < y_haut:
        return -1

    if x_bas > y_bas:
        return 1
    if x_bas < y_bas:
        return -1

    return 0



def montgomery(a, b, n, m):
    c = multiplication(a, b)
    q = modphi(multiplication(modphi(c), m))
    somme, ret = plus(c, multiplication(q, n))
    u = divphi(somme)
    
    if ret == 1 or comparer(u, n) >= 0:
        u = moins(u, n)
    return u
            


print(toint([5,1]))
print(tolist(2**64 + 5))
